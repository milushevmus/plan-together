"""Build static mobile wireframes for review and Miro import."""

from html import escape
from pathlib import Path
import json

ROOT = Path(__file__).parent
OUT = ROOT / "wireframes"
OUT.mkdir(exist_ok=True)

CSS = """*{box-sizing:border-box}html,body{margin:0;padding:0;font-family:Arial,sans-serif;color:#1a1a1a;background:#fff}
body{width:390px;height:844px}.phone{height:844px;display:flex;flex-direction:column;background:#fff}
.status{height:32px;padding:8px 20px;font-size:12px;display:flex;justify-content:space-between}
.top{display:flex;align-items:center;gap:12px;padding:12px 20px;border-bottom:1px solid #e7e7e7;height:60px}
.top strong{font-size:18px}.back{font-size:24px;font-weight:bold}.step{margin-left:auto;font-size:12px;color:#595959}
main{flex:1;min-height:0;padding:24px 20px 16px;overflow:auto}.status,.top,footer{flex-shrink:0}h1{font-size:26px;line-height:1.2;margin:0 0 12px}h2{font-size:18px;line-height:1.25;margin:0 0 10px}p{font-size:14px;line-height:1.45;margin:0 0 16px;color:#595959}
.eyebrow{font-size:12px;font-weight:bold;color:#595959;margin-bottom:10px}.section{margin-top:24px}.label{font-size:14px;font-weight:bold;display:block;margin:0 0 10px}.field{border:1px solid #b0b0b0;border-radius:8px;padding:16px;font-size:18px;background:#fff;min-height:54px}.helper{font-size:12px;line-height:1.45;color:#595959;margin-top:10px}
.chips{display:flex;flex-wrap:wrap;gap:10px}.chip{padding:10px 12px;border:1px solid #b0b0b0;border-radius:20px;font-size:14px;background:#fff}.chip.on{border-color:#1a1a1a;background:#f7f7f7;font-weight:bold}.row{display:flex;gap:12px}.row>*{flex:1}.card{border:1px solid #b0b0b0;border-radius:12px;padding:16px;margin-bottom:12px}.card h2{margin-bottom:8px}.card p{margin:0 0 10px}.meta{font-size:12px;color:#595959;margin-bottom:10px}.small{font-size:12px;line-height:1.45}.tag{display:inline-block;font-size:12px;background:#f7f7f7;padding:6px 10px;border:1px solid #e7e7e7;border-radius:12px}.banner{padding:14px;border:1px solid #b0b0b0;border-radius:8px;background:#f7f7f7;margin-bottom:16px;font-size:14px;line-height:1.4}.summary{font-size:14px;line-height:1.6;margin-bottom:16px;color:#595959}
footer{padding:16px 20px 20px;border-top:1px solid #e7e7e7}.button{display:block;width:100%;min-height:50px;padding:14px 16px;font-family:inherit;font-size:16px;font-weight:bold;border:2px solid #1a1a1a;border-radius:26px;text-align:center;background:#f7f7f7;color:#1a1a1a}.button.secondary{margin-top:10px;border:1px solid #b0b0b0;background:#fff}.button:disabled{color:#595959;border-color:#b0b0b0}.footer-note{text-align:center;font-size:12px;color:#595959;margin-bottom:12px}.nav{width:110px;height:4px;border-radius:4px;background:#313131;margin:18px auto 0}
.person{width:96px;height:96px;border:1px solid #b0b0b0;border-radius:48px;display:flex;align-items:center;justify-content:center;font-size:33px;font-weight:bold;margin:36px auto 24px;background:#f7f7f7}.center{text-align:center}.center p{max-width:300px;margin-left:auto;margin-right:auto}.spacious{padding-top:52px}.notice{margin-top:32px;padding:20px;background:#f7f7f7;border-radius:8px;font-size:14px;line-height:1.6;color:#595959}.choice{display:flex;align-items:flex-start;gap:12px}.box{flex:none;width:24px;height:24px;border:1px solid #1a1a1a;border-radius:4px;display:flex;align-items:center;justify-content:center;font-size:18px;color:#1a1a1a;background:#fff}.choice .box{margin-top:2px}.picked{border:2px solid #1a1a1a;background:#f7f7f7}.listitem{display:flex;gap:12px;align-items:flex-start;padding:16px 0;border-bottom:1px solid #e7e7e7;font-size:14px;line-height:1.45}.error{font-size:14px;font-weight:bold;margin-top:10px}.spinner{width:64px;height:64px;border:6px solid #e7e7e7;border-top-color:#313131;border-radius:50%;margin:24px auto}.progress{font-size:14px;margin-top:16px;color:#595959}.detail{font-size:14px;font-weight:bold}.separate{margin-top:24px;padding-top:20px;border-top:1px solid #e7e7e7}
"""

SCREENS = []


def add(number, slug, title, content, action, *, top="Plan Together", step="", note="", secondary="", back=True):
    filename = f"{number:02d}-{slug}.html"
    footer = (f'<div class="footer-note">{note}</div>' if note else "")
    footer += f'<button type="button" class="button">{action}</button>'
    if secondary:
        footer += f'<button type="button" class="button secondary">{secondary}</button>'
    html = f'''<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=390, initial-scale=1"><title>{number:02d} {escape(title)}</title><style>{CSS}</style></head>
<body><div class="phone"><div class="status"><span>9:41</span><span>100%</span></div>
<header class="top">{'<span class="back" aria-label="Back">‹</span>' if back else ''}<strong>{escape(top)}</strong><span class="step">{escape(step)}</span></header>
<main>{content}</main><footer>{footer}<div class="nav"></div></footer></div></body></html>'''
    (OUT / filename).write_text(html)
    SCREENS.append({"number": number, "file": filename, "title": title})


def chips(items, selected=()):
    return '<div class="chips">' + ''.join(f'<span class="chip{" on" if name in selected else ""}">{"✓ " if name in selected else ""}{escape(name)}</span>' for name in items) + '</div>'


def preferences(name, selected):
    return f'''<div class="eyebrow">GET TO KNOW EACH PERSON</div><h1>{name}'s preferences</h1><p>Choose what you enjoy and what to avoid.</p>
<label class="label">Display name</label><div class="field">{name}</div>
<div class="section"><div class="label">Interests</div>{chips(['Photography','Outdoors','Creativity','Games','Food','Music'], selected)}</div>
<div class="section"><div class="label">Maximum activity intensity</div>{chips(['Light','Moderate','Energetic'], ['Light'])}</div>
<div class="section"><div class="label">Activity categories to avoid</div>{chips(['Cooking','Sports','Crowds','Crafts'])}<div class="helper">Avoided categories never appear.</div></div>'''


PLANS = [
    ("Photography walk", "45 min", "Photograph five interesting details.", "Alex: photography. Sam: outdoors."),
    ("Observation challenge", "30 min", "Spot five details on a short walk.", "Alex: creativity. Sam: games."),
    ("Sketch walk", "40 min", "Walk and sketch one detail together.", "Alex: creativity. Sam: outdoors."),
]


def cards(vote=False, selected=(), count=3):
    content = ""
    for i, (title, duration, desc, reason) in enumerate(PLANS[:count]):
        check = '✓' if i in selected else ''
        body = f'<h2>{title}</h2><div class="meta">Est. {duration} · EUR 0 total · Outdoors · Light</div><p>{desc}</p><div class="small">Fits {reason}</div>'
        if vote:
            body = f'<div class="choice"><span class="box">{check}</span><div>{body}</div></div>'
        else:
            body += '<div class="detail" style="margin-top:10px">View steps</div>'
        content += f'<article class="card{" picked" if i in selected else ""}">{body}</article>'
    return content


def handover(name, purpose, text):
    return f'<div class="center spacious"><div class="eyebrow">HAND OVER THE PHONE</div><div class="person">{name[0]}</div><h1>Pass to {name}</h1><p>{text}</p><div class="notice">Next: {purpose}<br>Tap below when {name} is ready.</div></div>'


add(1, "sessions", "Sessions", '''<h1>Find a plan you both like</h1><p>Two people. One phone. A little time together.</p>
<div class="banner">Choose privately, then reveal your<br>shared favourites.</div>
<div class="section"><h2>Active sessions</h2><div class="card"><h2>Alex + Sam</h2><div class="meta">60 min · EUR 0 total · Outdoors</div><span class="tag">Draft · Continue setup</span></div></div>
<div class="section"><h2>Saved plans</h2><div class="card"><h2>Photography walk</h2><div class="meta">Alex + Sam · Est. 45 min</div><span class="tag">Saved · 1 of 3 steps checked</span></div></div>
<div class="helper">Your sessions and saved plans stay on this device.</div>''', "New session", back=False)

add(2, "session-setup", "Session setup", '''<h1>What works for<br>both of you?</h1><p>Start with your shared time and budget.</p>
<label class="label">Available time, in minutes</label><div class="field">60</div><div style="margin-top:10px">''' + chips(['30','60','90'],['60']) + '''</div>
<div class="section"><div class="row"><div><label class="label">Total budget for two</label><div class="field">0</div></div><div style="max-width:100px"><label class="label">Currency</label><div class="field">EUR</div></div></div><div class="helper">This is the total amount for both people.</div></div>
<div class="section"><div class="label">Setting</div>''' + chips(['Indoors','Outdoors','Either'],['Outdoors']) + '''</div>
<div class="notice">Time and cost are estimates.<br>Plans must fit your limits.</div>''', "Continue", top="New session", step="1 of 3")

add(3, "alex-preferences", "Alex preferences", preferences("Alex", ["Photography","Creativity"]), "Save Alex's preferences", top="Your preferences", step="2 of 3")
add(4, "handover-preferences", "Pass to Sam for preferences", handover("Sam", "your preferences", "Sam adds their interests and<br>limits."), "I'm Sam, I'm ready", top="Your preferences", step="2 of 3", back=False)
add(5, "sam-preferences", "Sam preferences", preferences("Sam", ["Outdoors","Games"]), "Find our plans", top="Your preferences", step="3 of 3")

add(6, "suggested-plans", "Suggested plans", '<h1>Three plans for you</h1><div class="summary">Alex + Sam · 60 min · EUR 0 total · Outdoors<br><span class="tag">Curated plans</span></div>' + cards(), "Start private choices", top="Explore together", note="Alex chooses, then Sam. Pick any plans you like.")
add(7, "handover-alex-choices", "Pass to Alex for choices", handover("Alex", "your private choices", "Choose the plans you would enjoy. Sam will choose afterwards without seeing your picks."), "I'm Alex, I'm ready", top="Private choices", step="Alex first", back=False)
add(8, "alex-private-choices", "Alex private choices", '<h1>Alex, what would you enjoy?</h1><p>Pick any plans you like. Sam will choose next.</p>' + cards(True,[0,1]), "Finish my choices", top="Alex's turn", step="1 of 2", note="2 plans selected")
add(9, "handover-sam-choices", "Pass to Sam for choices", handover("Sam", "your private choices", "Alex has finished. Their choices stay hidden until you both finish."), "I'm Sam, I'm ready", top="Private choices", step="Sam next", back=False)
add(10, "sam-private-choices", "Sam private choices", '<h1>Sam, what would you enjoy?</h1><p>Your choices are independent. Pick any plans you like.</p>' + cards(True,[0,2]), "Reveal together", top="Sam's turn", step="2 of 2", note="2 plans selected")

add(11, "mutual-reveal", "Mutual favourites", '''<div class="eyebrow">ALEX + SAM</div><h1>You both picked this</h1><p>One shared favourite. Take a look together.</p><article class="card"><span class="tag">Shared favourite</span><h2 style="margin-top:16px">Photography walk</h2><div class="meta">Est. 45 min · EUR 0 total · Outdoors · Light</div><p>Photograph five interesting details.</p><div class="small">Fits Alex's photography and Sam's interest in being outdoors.</div><div class="separate"><div class="label">Your plan</div><p>1. Choose a familiar nearby walking area.<br>2. Find and photograph five interesting details.<br>3. Share your favourite photo with each other.</p></div></article><div class="helper">If several plans match, choose one together.</div>''', "Save photography walk", top="Your shared choice", secondary="Choose again")

def saved(completed=False):
    status = "Completed" if completed else "Saved on this device"
    checked = [0,1,2] if completed else [0]
    body = f'<span class="tag">{status}</span><h1 style="margin-top:16px">Photography walk</h1><div class="summary">Alex + Sam<br>Est. 45 min · EUR 0 total · Outdoors · Light</div><p>Photograph five interesting details.</p><h2 class="section">Your checklist</h2>'
    steps = ['Choose a familiar nearby walking area.','Find and photograph five interesting details.','Share your favourite photo with each other.']
    body += ''.join(f'<div class="listitem"><span class="box">{"✓" if i in checked else ""}</span><span>{text}</span></div>' for i,text in enumerate(steps))
    body += f'<div class="progress">{len(checked)} of 3 steps checked</div><div class="notice">Your checklist is saved as you go.<br>Reopen this plan from Sessions.</div><div class="helper">Source: Curated plan. Time and cost are estimates.</div>'
    return body

add(12, "saved-plan", "Saved plan", saved(), "Mark completed", top="Saved plan", secondary="Back to sessions")

add(13, "loading", "Preparing plans", '<div class="center spacious"><div class="eyebrow">ALEX + SAM</div><h1>Preparing your plans</h1><div class="spinner"></div><p>Checking your limits and personalising<br>the eligible plans.</p><div class="notice">Your session is saved.<br>If personalisation is unavailable,<br>continue with curated plans.</div></div>', "Back to session", top="Finding plans", back=False)
add(14, "no-eligible-plans", "No eligible plans", '<div class="center spacious"><h1>No activities fit these settings</h1><p>Your time, budget and both people\'s limits are still respected.</p><div class="notice">Alex + Sam<br>60 min · EUR 0 total · Outdoors<br>Maximum intensity: Light</div><p style="margin-top:24px">Try changing your time or setting. Your entered preferences are kept.</p></div>', "Edit session", top="Your plans", secondary="Edit preferences")
add(15, "two-eligible-plans", "Only two eligible plans", '<h1>Two plans fit your settings</h1><div class="banner">Only two activities meet all your limits. You can still choose from these.</div><div class="summary">Alex + Sam · 60 min · EUR 0 total · Outdoors<br><span class="tag">Curated plans</span></div>' + cards(count=2), "Start private choices", top="Explore together")
add(16, "no-mutual-favourites", "No mutual favourites", '<div class="center spacious"><div class="eyebrow">ALEX + SAM</div><h1>No shared favourites this time</h1><p>You chose different plans. Have another look together and try again.</p><div class="notice">Choose again with the same plans.<br>Or adjust your preferences.</div></div>', "Choose again", top="Your shared choice", secondary="Adjust preferences", note="Choosing again starts a fresh private round.")
add(17, "ai-fallback", "AI unavailable - curated plans", '<h1>Three plans for you</h1><div class="banner">Personalisation unavailable.<br>Showing curated plans.</div><div class="summary">Alex + Sam · 60 min · EUR 0 total · Outdoors<br><span class="tag">Curated plans</span></div>' + cards(), "Start private choices", top="Explore together")
add(18, "completed-plan", "Completed plan", saved(True), "Back to sessions", top="Completed plan", back=False)

manifest = {"device_type":"mobile", "orientation":"portrait", "width":390, "height":844, "screens":SCREENS,
            "groups":[{"name":"Setup and explore","screens":[s['file'] for s in SCREENS[:6]]},
                      {"name":"Private choices and shared plan","screens":[s['file'] for s in SCREENS[6:12]]},
                      {"name":"Recovery and alternate states","screens":[s['file'] for s in SCREENS[12:]]}]}
(OUT / "manifest.json").write_text(json.dumps(manifest,indent=2))
gallery=''.join(f'<article><h2>{s["number"]:02d} {escape(s["title"])}</h2><iframe title="{escape(s["title"])}" src="{s["file"]}"></iframe><a href="{s["file"]}">Open screen</a></article>' for s in SCREENS)
(OUT / "index.html").write_text(f'''<!doctype html><html lang="en"><head><meta charset="utf-8"><title>Plan Together wireframes</title><style>
body{{font-family:Arial,sans-serif;background:#f7f7f7;color:#1a1a1a;padding:32px}}h1{{font-size:33px}}p{{max-width:900px;line-height:1.6}}.grid{{display:grid;grid-template-columns:repeat(auto-fit,minmax(390px,1fr));gap:32px}}article{{width:390px}}article h2{{font-size:18px;height:44px}}iframe{{display:block;width:390px;height:844px;border:1px solid #b0b0b0;border-radius:12px;background:#fff}}a{{display:block;margin-top:12px;color:#1a1a1a}}
</style></head><body><h1>Plan Together: initial wireframes</h1><p>Static design proposal for two people sharing one Android phone. Screens 01-12 show the main journey. Screens 13-18 cover recovery and alternate states. Names, catalogue content and values are illustrative. These screens do not implement the app.</p><div class="grid">{gallery}</div></body></html>''')
print(f"Prepared {len(SCREENS)} screens in {OUT}")
