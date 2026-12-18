// LingoFlix YouTube bubble v1 — learn from the video you are already watching.
(() => {
  if (window.__lingoflix) return; window.__lingoflix = true;
  const DICT = {the:"ה",be:"להיות",to:"ל",of:"של",and:"ו",a:"אחד",in:"ב",that:"ש",it:"זה",was:"היה",for:"בשביל",on:"על",are:"הם",with:"עם",as:"כמו",i:"אני",his:"שלו",they:"הם",at:"ב",be:"להיות",this:"זה",have:"יש",from:"מ",or:"או",one:"אחד",had:"היה לו",by:"על ידי",word:"מילה",but:"אבל",what:"מה",some:"כמה",we:"אנחנו",can:"יכול",out:"החוצה",other:"אחר",were:"היו",all:"כל",there:"שם",when:"מתי",up:"למעלה",use:"להשתמש",your:"שלך",how:"איך",said:"אמר",an:"אחד",each:"כל אחד",she:"היא",which:"איזה",their:"שלהם",will:"יהיה",how:"איך",if:"אם",will:"יהיה",way:"דרך",many:"הרבה",then:"אז",them:"אותם",would:"היה",write:"לכתוב",like:"כמו/לאהוב",so:"כך",these:"אלה",her:"שלה",long:"ארוך",make:"לעשות",thing:"דבר",see:"לראות",him:"אותו",two:"שתיים",has:"יש לו",look:"להסתכל",more:"יותר",day:"יום",could:"יכול היה",go:"ללכת",come:"לבוא",did:"עשה",number:"מספר",sound:"צליל",no:"לא",most:"רוב",people:"אנשים",my:"שלי",over:"מעל",know:"לדעת",water:"מים",than:"מאשר",call:"לקרוא",first:"ראשון",who:"מי",may:"אולי",down:"למטה",side:"צד",been:"היה",now:"עכשיו",find:"למצוא",any:"כל",new:"חדש",work:"עבודה",part:"חלק",take:"לקחת",get:"לקבל",place:"מקום",made:"עשה",live:"לחיות",where:"איפה",after:"אחרי",back:"חזרה",little:"קטן",only:"רק",round:"עגול",man:"איש",year:"שנה",came:"בא",show:"להראות",every:"כל",good:"טוב",me:"אותי",give:"לתת",our:"שלנו",under:"מתחת",name:"שם",very:"מאוד",through:"דרך",just:"רק",form:"צורה",sentence:"משפט",great:"גדול",think:"לחשוב",say:"לומר",help:"לעזור",low:"נמוך",line:"שורה",differ:"להבדיל",turn:"לפנות",cause:"סיבה",much:"הרבה",mean:"להתכוון",before:"לפני",move:"לזוז",right:"ימין/נכון",boy:"ילד",old:"ישן",too:"גם",same:"אותו",tell:"לספר",does:"עושה",set:"להגדיר",three:"שלוש",want:"לרצות",air:"אוויר",well:"טוב",also:"גם",play:"לשחק",small:"קטן",end:"סוף",put:"לשים",home:"בית",read:"לקרוא",hand:"יד",port:"נמל",large:"גדול",spell:"לאיית",add:"להוסיף",even:"אפילו",land:"ארץ",here:"כאן",must:"חייב",big:"גדול",high:"גבוה",such:"כזה",follow:"לעקוב",act:"לפעול",why:"למה",ask:"לשאול",men:"אנשים",change:"לשנות",went:"הלך",light:"אור",kind:"סוג",off:"כבוי",need:"צריך",house:"בית",picture:"תמונה",try:"לנסות",us:"אותנו",again:"שוב",animal:"חיה",point:"נקודה",mother:"אמא",world:"עולם",near:"קרוב",build:"לבנות",self:"עצמי",earth:"אדמה",father:"אבא",love:"אהבה",time:"זמן",never:"אף פעם",really:"באמת",something:"משהו",going:"הולך",thought:"מחשבה",feel:"להרגיש",talk:"לדבר",happen:"לקרות",believe:"להאמין",sorry:"מצטער",please:"בבקשה",thank:"תודה",yes:"כן",okay:"בסדר",right:"נכון",maybe:"אולי",always:"תמיד",because:"כי",thing:"דבר",things:"דברים",way:"דרך",little:"קטן",better:"טוב יותר",best:"הכי טוב",friend:"חבר",friends:"חברים",life:"חיים",story:"סיפור",morning:"בוקר",night:"לילה",today:"היום",tomorrow:"מחר",yesterday:"אתמול",beautiful:"יפה",important:"חשוב",different:"שונה",together:"ביחד",family:"משפחה",happy:"שמח",afraid:"מפחד",remember:"לזכור",forget:"לשכוח",understand:"להבין",learn:"ללמוד",watch:"לצפות",listen:"להקשיב",speak:"לדבר",question:"שאלה",answer:"תשובה",problem:"בעיה",money:"כסף",happy:"שמח",ready:"מוכן",sure:"בטוח",wait:"לחכות",stop:"לעצור",start:"להתחיל",finish:"לסיים",open:"לפתוח",close:"לסגור",eat:"לאכול",drink:"לשתות",sleep:"לישון",walk:"ללכת",run:"לרוץ",drive:"לנהוג",buy:"לקנות",sell:"למכור",win:"לנצח",lose:"להפסיד",kill:"להרוג",die:"למות",dead:"מת",alive:"חי",strong:"חזק",weak:"חלש",fast:"מהיר",slow:"איטי",easy:"קל",hard:"קשה",difficult:"קשה",true:"אמת",false:"שקר",wrong:"טעות",correct:"נכון"};
  const lines = []; let state = {xp:0, hearts:5, words:{}, streak:0};
  chrome.storage.local.get(['lf_state'], r => { if (r.lf_state) state = Object.assign(state, r.lf_state); renderStats(); });
  const save = () => chrome.storage.local.set({lf_state: state});
  const clean = s => s.replace(/\s+/g,' ').trim();
  // Capture captions as they appear on screen.
  setInterval(() => {
    const segs = [...document.querySelectorAll('.ytp-caption-segment')].map(e=>clean(e.textContent)).filter(Boolean);
    const text = clean(segs.join(' '));
    if (text && (!lines.length || lines[lines.length-1].text !== text)) {
      lines.push({text, t: document.querySelector('video')?.currentTime || 0});
      if (lines.length > 80) lines.shift();
      if (panel.classList.contains('open') && tab === 'watch') render();
    }
  }, 700);
  const bubble = document.createElement('button'); bubble.id = 'lf-bubble'; bubble.title = 'LingoFlix — להבין יותר טוב';
  bubble.innerHTML = '<svg viewBox="0 0 24 24"><path d="M4 5a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H9l-5 4V5zm4 4.5v2h8v-2H8zm0 3.5v2h5v-2H8z"/></svg>';
  const panel = document.createElement('aside'); panel.id = 'lf-panel';
  panel.innerHTML = `<header><h1>Lingo<span>Flix</span></h1><span class="lf-muted">מבינים את הסרטון</span><button id="lf-close" aria-label="סגור">✕</button></header>
    <div id="lf-stats"></div>
    <nav id="lf-tabs">
      <button class="lf-tab" data-tab="watch">כתוביות</button>
      <button class="lf-tab" data-tab="quiz">חידון</button>
      <button class="lf-tab" data-tab="ask">הבנה</button>
      <button class="lf-tab" data-tab="words">המילים שלי</button>
    </nav><div id="lf-body"></div>`;
  document.body.append(bubble, panel);
  let tab = 'watch';
  const body = panel.querySelector('#lf-body');
  function renderStats(){ panel.querySelector('#lf-stats').innerHTML =
    `<div class="lf-stat"><b>${state.xp}</b>XP</div><div class="lf-stat"><b>${'♥'.repeat(Math.max(0,state.hearts))||'—'}</b>לבבות</div><div class="lf-stat"><b>${Object.keys(state.words).length}</b>מילים</div>`; }
  bubble.onclick = () => { panel.classList.toggle('open'); render(); };
  panel.querySelector('#lf-close').onclick = () => panel.classList.remove('open');
  panel.querySelectorAll('.lf-tab').forEach(b => b.onclick = () => { tab = b.dataset.tab; render(); });
  const esc = s => s.replace(/[&<>"]/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'}[c]));
  function recent(n=6){ return lines.slice(-n); }
  function render(){
    panel.querySelectorAll('.lf-tab').forEach(b=>b.classList.toggle('on', b.dataset.tab===tab));
    renderStats();
    if (tab==='watch') return renderWatch();
    if (tab==='quiz') return renderQuiz();
    if (tab==='ask') return renderAsk();
    return renderWords();
  }
  function noCaptions(){
    body.innerHTML = `<div class="lf-card"><b>עדיין אין כתוביות</b><p class="lf-muted">הפעל כתוביות (CC) בנגן יוטיוב, צפה כמה שניות, ואז חזור לכאן. הבועה קוראת את הכתוביות שמופיעות על המסך.</p></div>`;
  }
  function renderWatch(){
    const r = recent(8);
    if (!r.length) return noCaptions();
    body.innerHTML = `<p class="lf-muted">לחץ על מילה כדי לראות תרגום ולשמור אותה למילון החי.</p>` +
      r.map(l=>`<div class="lf-line">${l.text.split(' ').map(w=>`<span class="lf-word" data-w="${esc(w.replace(/[^A-Za-z'-]/g,''))}">${esc(w)}</span>`).join(' ')}</div>`).join('') +
      `<div id="lf-trans"></div>`;
    body.querySelectorAll('.lf-word').forEach(el=>el.onclick=()=>translate(el.dataset.w));
  }
  async function translate(word){
    if (!word) return;
    const key = word.toLowerCase(); const box = body.querySelector('#lf-trans');
    let he = DICT[key];
    if (!he) {
      box.innerHTML = `<div class="lf-card">מתרגם…</div>`;
      try { const r = await fetch(`https://api.mymemory.translated.net/get?q=${encodeURIComponent(key)}&langpair=en|he`);
        const j = await r.json(); he = j?.responseData?.translatedText || 'לא נמצא תרגום'; }
      catch { he = 'התרגום החינמי לא זמין כרגע'; }
    }
    state.words[key] = {he, seen:(state.words[key]?.seen||0)+1, mastery: state.words[key]?.mastery||0, last: Date.now()};
    save(); renderStats();
    box.innerHTML = `<div class="lf-card"><b dir="ltr">${esc(word)}</b> — <span class="lf-he">${esc(he)}</span><p class="lf-muted">נשמרה למילון החי. היא תחזור אליך בחידונים.</p></div>`;
  }
  function candidates(){
    const pool = new Map();
    recent(14).forEach(l=>l.text.split(/\s+/).forEach(w=>{ const k=w.replace(/[^A-Za-z'-]/g,'').toLowerCase();
      if (k.length>3 && DICT[k]) pool.set(k, l.text); }));
    Object.keys(state.words).forEach(k=>{ if(DICT[k]||state.words[k].he) pool.set(k, pool.get(k)||''); });
    return [...pool.entries()];
  }
  function renderQuiz(){
    const c = candidates();
    if (c.length < 4) { if(!lines.length) return noCaptions();
      body.innerHTML = `<div class="lf-card"><b>עוד קצת צפייה</b><p class="lf-muted">צריך עוד כמה שורות כתוביות כדי לבנות חידון הוגן מהסרטון הזה.</p></div>`; return; }
    const [word, line] = c[Math.floor(Math.random()*c.length)];
    const he = state.words[word]?.he || DICT[word];
    const wrong = c.filter(([k])=>k!==word).sort(()=>Math.random()-.5).slice(0,3).map(([k])=>state.words[k]?.he||DICT[k]);
    const opts = [...wrong, he].sort(()=>Math.random()-.5);
    body.innerHTML = `<p class="lf-muted">מה המשמעות של המילה מהסרטון?</p>
      <div class="lf-line" style="text-align:center;font-size:26px;font-weight:700">${esc(word)}</div>
      ${line?`<p class="lf-muted" dir="ltr" style="text-align:left">“${esc(line)}”</p>`:''}
      ${opts.map(o=>`<button class="lf-opt" data-o="${esc(o)}">${esc(o)}</button>`).join('')}
      <div id="lf-feedback"></div>`;
    body.querySelectorAll('.lf-opt').forEach(b=>b.onclick=()=>{
      const ok = b.dataset.o === he;
      b.classList.add(ok?'good':'bad');
      if (ok){ state.xp+=10; state.streak++; if(state.words[word]) state.words[word].mastery=Math.min(5,(state.words[word].mastery||0)+1); }
      else { state.hearts=Math.max(0,state.hearts-1); state.streak=0;
        if(!state.words[word]) state.words[word]={he,seen:1,mastery:0,last:Date.now()}; }
      save(); renderStats();
      body.querySelector('#lf-feedback').innerHTML =
        `<div class="lf-card" style="margin-top:14px">${ok?'נכון. +10 XP':'לא בדיוק. המילה נשמרה לחזרה.'}<button class="lf-btn" id="lf-next">שאלה הבאה</button></div>`;
      body.querySelector('#lf-next').onclick = renderQuiz;
    });
  }
  // Comprehension: local generation now, same shape an AI API will fill later.
  function comprehensionQuestions(){
    const r = recent(10); if (!r.length) return [];
    const joined = r.map(l=>l.text).join(' ');
    const qs = [{q:'מה קרה בקטע האחרון שראית? ספר במשפט אחד באנגלית או בעברית.', hint:r[r.length-1].text}];
    const who = joined.match(/\b(he|she|they|we|you)\b/i);
    if (who) qs.push({q:'מי מדבר או פועל בקטע הזה, ומה הוא רוצה?', hint:joined.slice(0,180)});
    qs.push({q:'איזו מילה או ביטוי מהקטע לא הבנת? לחץ עליה בלשונית הכתוביות.', hint:''});
    return qs;
  }
  function renderAsk(){
    const qs = comprehensionQuestions();
    if (!qs.length) return noCaptions();
    body.innerHTML = `<p class="lf-muted">שאלות הבנה על הקטע האחרון. בגרסה הבאה סוכן AI יקרא את הכתוביות וישוחח איתך עליהן.</p>` +
      qs.map((x,i)=>`<div class="lf-card"><b>${esc(x.q)}</b>${x.hint?`<p class="lf-muted" dir="ltr" style="text-align:left">“${esc(x.hint)}”</p>`:''}
        <textarea id="lf-ans-${i}" rows="2" style="width:100%;margin-top:10px;background:#101014;color:#f5f1ea;border:1px solid #33333f;border-radius:12px;padding:10px" placeholder="התשובה שלך…"></textarea></div>`).join('') +
      `<button class="lf-btn" id="lf-check">סיימתי, בדוק אותי</button><div id="lf-ask-feedback"></div>`;
    body.querySelector('#lf-check').onclick = () => {
      const answered = qs.filter((_,i)=>body.querySelector('#lf-ans-'+i).value.trim().length>2).length;
      const gain = answered*15; state.xp += gain; save(); renderStats();
      body.querySelector('#lf-ask-feedback').innerHTML =
        `<div class="lf-card" style="margin-top:14px">ענית על ${answered} מתוך ${qs.length}. +${gain} XP. המשך לצפות, ואז חזור לבועה בקטע הבא.</div>`;
    };
  }
  function renderWords(){
    const entries = Object.entries(state.words).sort((a,b)=>(a[1].mastery||0)-(b[1].mastery||0));
    if (!entries.length){ body.innerHTML = `<div class="lf-card"><b>המילון החי ריק</b><p class="lf-muted">לחץ על מילים בלשונית הכתוביות והן יישמרו כאן ויחזרו בחידונים.</p></div>`; return; }
    body.innerHTML = `<p class="lf-muted">מסודר מהחלשות לחזקות. אלה המילים שיחזרו אליך.</p>` +
      entries.map(([w,v])=>`<div class="lf-card"><b dir="ltr">${esc(w)}</b> — <span class="lf-he">${esc(v.he||'')}</span>
        <span class="lf-muted"> · שליטה ${v.mastery||0}/5 · נראתה ${v.seen||1} פעמים</span></div>`).join('') +
      `<button class="lf-btn" id="lf-drill">חזק את המילים החלשות</button>`;
    body.querySelector('#lf-drill').onclick = () => { tab='quiz'; render(); };
  }
})();
