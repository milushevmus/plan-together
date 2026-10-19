// Convert the rendered static drafts into editable native Miro frames and widgets.
const { chromium } = require('/Users/mm/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
const fs = require('fs');
const path = require('path');
const { pathToFileURL } = require('url');
const root = path.join(__dirname, 'wireframes');
const manifest = JSON.parse(fs.readFileSync(path.join(root, 'manifest.json'), 'utf8'));
const xml = value => String(value).replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;');

(async () => {
  const browser = await chromium.launch({ headless: true, executablePath: '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome' });
  const page = await browser.newPage({ viewport: { width: 390, height: 1100 }, deviceScaleFactor: 1 });
  const frames = [];
  const report = [];
  fs.mkdirSync('/private/tmp/plan-together-wireframe-qa', { recursive: true });
  for (const screen of manifest.screens) {
    await page.goto(pathToFileURL(path.join(root, screen.file)).href);
    // Native board frames show the complete scroll content. The HTML preserves
    // the actual 844px viewport and pinned bottom action for browser review.
    await page.addStyleTag({ content: 'body{height:auto}.phone{height:auto;min-height:844px}main{overflow:visible;flex:1 0 auto}' });
    const data = await page.evaluate(() => {
      const phone = document.querySelector('.phone');
      const height = Math.ceil(phone.getBoundingClientRect().height);
      const shapes = [], texts = [];
      const color = value => {
        const match = value.match(/^rgba?\((\d+), (\d+), (\d+)(?:, ([\d.]+))?\)$/);
        if (!match || match[4] === '0') return null;
        return '#' + match.slice(1, 4).map(n => Number(n).toString(16).padStart(2, '0')).join('');
      };
      for (const el of phone.querySelectorAll('*')) {
        const st = getComputedStyle(el), rect = el.getBoundingClientRect();
        if (!rect.width || !rect.height || st.display === 'none') continue;
        const fill = color(st.backgroundColor);
        const widths = [st.borderTopWidth, st.borderRightWidth, st.borderBottomWidth, st.borderLeftWidth].map(parseFloat);
        const fullBorder = widths.every(n => n > 0);
        const border = color(st.borderTopColor);
        if ((fill || fullBorder) && rect.width >= 8 && rect.height >= 8) {
          shapes.push({ x:rect.x, y:rect.y, w:rect.width, h:rect.height, radius:parseFloat(st.borderTopLeftRadius)||0, fill:fill||'#ffffff', border:fullBorder?border:null });
        } else if (el.classList.contains('nav')) {
          shapes.push({ line:true, x:rect.x, y:rect.y+2, w:rect.width, border:'#313131', weight:4 });
        }
        if (!fullBorder && widths[2] > 0) shapes.push({ line:true, x:rect.x, y:rect.bottom, w:rect.width, border:color(st.borderBottomColor)||'#e7e7e7', weight:1 });
        if (!fullBorder && widths[0] > 0) shapes.push({ line:true, x:rect.x, y:rect.y, w:rect.width, border:border||'#e7e7e7', weight:1 });
      }
      const walker = document.createTreeWalker(phone, NodeFilter.SHOW_TEXT);
      let node;
      while ((node = walker.nextNode())) {
        const parent=node.parentElement;
        if (!node.textContent.trim() || ['STYLE','SCRIPT'].includes(parent.tagName)) continue;
        const st=getComputedStyle(parent);
        if (st.display==='none' || st.visibility==='hidden') continue;
        const size=parseFloat(st.fontSize), lineHeight=parseFloat(st.lineHeight)||size*1.2;
        const lines=[];
        for (const match of node.textContent.matchAll(/\S+/g)) {
          const range=document.createRange();
          range.setStart(node,match.index);range.setEnd(node,match.index+match[0].length);
          const rect=range.getClientRects()[0];
          if (!rect || !rect.width) continue;
          let line=lines.find(l=>Math.abs(l.y-rect.y)<1);
          if(!line){line={x:rect.x,y:rect.y,text:''};lines.push(line);}
          line.text+=(line.text?' ':'')+match[0];
        }
        for(const line of lines) texts.push({x:line.x,y:line.y+size*0.9,size,weight:parseInt(st.fontWeight,10)>=600?'bold':'normal',color:color(st.color)||'#1a1a1a',text:line.text});
      }
      return { height, shapes, texts, bodyWidth:document.body.scrollWidth };
    });
    if(data.height>1100 || data.bodyWidth>390)throw new Error(`Screen ${screen.number} exceeds its native grid cell`);
    const column=(screen.number-1)%6, row=Math.floor((screen.number-1)/6);
    const children=[`<rect data-type="frame" x="0" y="0" width="390" height="${data.height}" fill="#ffffff"/>`];
    let item=0;
    for(const shape of data.shapes){
      if(shape.line){children.push(`<line id="s${screen.number}-d${item++}" data-type="divider" x1="${shape.x.toFixed(1)}" y1="${shape.y.toFixed(1)}" x2="${(shape.x+shape.w).toFixed(1)}" y2="${shape.y.toFixed(1)}" stroke="${shape.border}" stroke-width="${shape.weight}"/>`);}
      else children.push(`<rect id="s${screen.number}-r${item++}" x="${shape.x.toFixed(1)}" y="${shape.y.toFixed(1)}" width="${shape.w.toFixed(1)}" height="${shape.h.toFixed(1)}" rx="${shape.radius}" fill="${shape.fill}" stroke="${shape.border||'none'}"${shape.border?' stroke-width="2"':''}/>`);
    }
    for(const text of data.texts)children.push(`<text id="s${screen.number}-t${item++}" x="${text.x.toFixed(1)}" y="${text.y.toFixed(1)}" font-family="arial" font-size="${text.size}" font-weight="${text.weight}" fill="${text.color}">${xml(text.text)}</text>`);
    frames.push(`<g id="screen-${screen.number}" transform="translate(${column*454},${row*1280})" data-frame="${String(screen.number).padStart(2,'0')} ${xml(screen.title)}">\n${children.join('\n')}\n</g>`);
    report.push({number:screen.number,height:data.height,widgets:item});
    if([3,6,10,17].includes(screen.number))await page.screenshot({path:`/private/tmp/plan-together-wireframe-qa/native-${screen.number}.png`,fullPage:true});
  }
  for(let i=0;i<3;i++)fs.writeFileSync(path.join(root,`miro-row-${i+1}.svg`),`<svg xmlns="http://www.w3.org/2000/svg">\n${frames.slice(i*6,i*6+6).join('\n')}\n</svg>`);
  fs.writeFileSync(path.join(root,'native-export-report.json'),JSON.stringify(report,null,2));
  await browser.close();
  console.log(JSON.stringify(report));
})().catch(error=>{console.error(error.message);process.exit(1)});
