// LingoFlix preview — shared logic. Everything runs on-device.
const $=s=>document.querySelector(s), $$=s=>[...document.querySelectorAll(s)];
const esc=s=>String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
function toast(t){let e=$('.toast');if(!e){e=document.createElement('div');e.className='toast';document.body.appendChild(e)}e.textContent=t;e.style.display='block';setTimeout(()=>e.style.display='none',2400)}

// ---------- navigation ----------
const PAGES=[['home','🏠','בית','../preview.html'],['library','📚','ספרייה','library.html'],['player','🎬','נגן','player.html'],['quiz','🎮','חידונים','quiz.html'],['chat','🤖','שיחה','ai-chat.html'],['words','🗂️','מילים','words.html'],['profile','👤','פרופיל','profile.html']];
function nav(active,inPreview=true){
  const n=document.createElement('nav');n.className='bottom';
  n.innerHTML=PAGES.map(([id,ic,label,href])=>{
    let h=href; if(!inPreview){h = id==='home' ? 'preview.html' : 'preview/'+href;}
    return `<a class="${id===active?'on':''}" href="${h}"><span class="ic">${ic}</span>${label}</a>`;
  }).join('');
  document.body.appendChild(n);
}

// ---------- stats / progress ----------
const Stats={
  get(){try{return JSON.parse(localStorage.getItem('lf_stats'))||{xp:0,streak:1,done:0,correct:0,total:0,hearts:5}}catch(e){return{xp:0,streak:1,done:0,correct:0,total:0,hearts:5}}},
  set(s){localStorage.setItem('lf_stats',JSON.stringify(s))},
  add(xp,ok){const s=this.get();s.xp+=xp;s.total++;if(ok)s.correct++;else s.hearts=Math.max(0,s.hearts-1);this.set(s);return s}
};

// ---------- my words ----------
const Words={
  get(){try{return JSON.parse(localStorage.getItem('lf_words'))||[]}catch(e){return[]}},
  save(w,tr){const a=this.get();const i=a.findIndex(x=>x.w.toLowerCase()===w.toLowerCase());
    if(i>=0){a[i].n=(a[i].n||1)+1}else a.unshift({w,tr,n:1});localStorage.setItem('lf_words',JSON.stringify(a))},
  remove(w){localStorage.setItem('lf_words',JSON.stringify(this.get().filter(x=>x.w!==w)))}
};

// ---------- dictionary (small built-in, demo) ----------
const DICT={the:'ה־ (יידוע)',a:'אחד/אחת',i:'אני',you:'אתה/את',we:'אנחנו',he:'הוא',she:'היא',it:'זה',is:'הוא/נמצא',are:'הם/אתם',was:'היה',have:'יש ל־',has:'יש לו/לה',do:'לעשות',go:'ללכת',come:'לבוא',see:'לראות',know:'לדעת',want:'לרצות',need:'צריך',love:'לאהוב',like:'לחבב',good:'טוב',bad:'רע',big:'גדול',small:'קטן',new:'חדש',old:'ישן/זקן',day:'יום',night:'לילה',time:'זמן',people:'אנשים',man:'איש',woman:'אישה',friend:'חבר',home:'בית',house:'בית',city:'עיר',world:'עולם',life:'חיים',way:'דרך',thing:'דבר',water:'מים',food:'אוכל',movie:'סרט',story:'סיפור',morning:'בוקר',today:'היום',tomorrow:'מחר',now:'עכשיו',here:'כאן',there:'שם',where:'איפה',what:'מה',why:'למה',how:'איך',when:'מתי',who:'מי',yes:'כן',no:'לא',please:'בבקשה',thanks:'תודה',sorry:'סליחה',hello:'שלום',wait:'לחכות',look:'להסתכל',listen:'להקשיב',speak:'לדבר',understand:'להבין',remember:'לזכור',forget:'לשכוח',help:'לעזור',work:'לעבוד/עבודה',play:'לשחק',run:'לרוץ',walk:'ללכת ברגל',eat:'לאכול',drink:'לשתות',sleep:'לישון',happy:'שמח',sad:'עצוב',beautiful:'יפה',amazing:'מדהים',great:'נהדר',little:'קטן/קצת',very:'מאוד',really:'באמת',always:'תמיד',never:'אף פעם',again:'שוב',together:'ביחד',alone:'לבד',ready:'מוכן',sure:'בטוח',maybe:'אולי',because:'כי/בגלל',but:'אבל',and:'ו־',or:'או',with:'עם',without:'בלי',for:'בשביל',from:'מ־',to:'ל־/אל',in:'ב־',on:'על',at:'ב־/אצל',of:'של',my:'שלי',your:'שלך',this:'זה',that:'ההוא/ש־',all:'הכל/כולם',more:'יותר',much:'הרבה',many:'הרבה',one:'אחד',two:'שניים',first:'ראשון',last:'אחרון',long:'ארוך',short:'קצר',fast:'מהר',slow:'לאט',easy:'קל',hard:'קשה',important:'חשוב',different:'שונה',same:'אותו',young:'צעיר',true:'נכון/אמיתי',right:'נכון/ימין',left:'שמאל',back:'חזרה/גב',door:'דלת',room:'חדר',car:'מכונית',money:'כסף',book:'ספר',music:'מוזיקה',school:'בית ספר',family:'משפחה',child:'ילד',mother:'אמא',father:'אבא',brother:'אח',sister:'אחות',king:'מלך',queen:'מלכה',hero:'גיבור',adventure:'הרפתקה',journey:'מסע',magic:'קסם',power:'כוח',heart:'לב',dream:'חלום',hope:'תקווה',fear:'פחד',danger:'סכנה',safe:'בטוח',free:'חופשי/חינם',open:'לפתוח/פתוח',close:'לסגור/קרוב',start:'להתחיל',stop:'לעצור',finish:'לסיים',win:'לנצח',lose:'להפסיד',find:'למצוא',take:'לקחת',give:'לתת',tell:'לספר/להגיד',ask:'לשאול',answer:'תשובה/לענות',question:'שאלה',word:'מילה',language:'שפה',learn:'ללמוד',teach:'ללמד',read:'לקרוא',write:'לכתוב',watch:'לצפות',think:'לחשוב',feel:'להרגיש',believe:'להאמין',try:'לנסות',keep:'לשמור/להמשיך',let:'לתת/לאפשר',make:'לעשות/ליצור',get:'לקבל',put:'לשים',call:'לקרוא/להתקשר',meet:'לפגוש',leave:'לעזוב',stay:'להישאר',live:'לחיות/לגור',die:'למות',kill:'להרוג',fight:'להילחם',save:'להציל/לשמור',change:'לשנות',follow:'לעקוב/ללכת אחרי',bring:'להביא',happen:'לקרות',mean:'להתכוון/משמעות',care:'אכפת',wish:'משאלה/לאחל',guess:'לנחש',promise:'להבטיח',secret:'סוד',truth:'אמת',lie:'שקר',idea:'רעיון',plan:'תוכנית',problem:'בעיה',place:'מקום',country:'מדינה/ארץ',sea:'ים',sun:'שמש',moon:'ירח',star:'כוכב',sky:'שמיים',fire:'אש',earth:'אדמה/כדור הארץ',wind:'רוח',rain:'גשם',snow:'שלג',tree:'עץ',animal:'חיה',dog:'כלב',cat:'חתול',horse:'סוס',bird:'ציפור',fish:'דג'};
const translate=w=>DICT[w.toLowerCase().replace(/[^a-z']/g,'')]||'— אין תרגום במילון הדמו —';
function speak(text){try{const u=new SpeechSynthesisUtterance(text);u.lang='en-US';speechSynthesis.speak(u)}catch(e){}}

// ---------- subtitles ----------
function parseSRT(text){
  const out=[];const blocks=text.replace(/\r/g,'').split(/\n\n+/);
  for(const b of blocks){const lines=b.split('\n').filter(Boolean);if(!lines.length)continue;
    const ti=lines.findIndex(l=>l.includes('-->'));if(ti<0){if(lines.join(' ').trim())out.push({start:out.length*4,end:out.length*4+3.5,text:lines.join(' ').replace(/<[^>]+>/g,'')});continue}
    const m=lines[ti].match(/(\d+):(\d+):(\d+)[,.](\d+)\s*-->\s*(\d+):(\d+):(\d+)[,.](\d+)/);if(!m)continue;
    const t=a=>(+a[1])*3600+(+a[2])*60+(+a[3])+(+a[4])/1000;
    out.push({start:t(m),end:t([0,m[5],m[6],m[7],m[8]]),text:lines.slice(ti+1).join(' ').replace(/<[^>]+>/g,'')});}
  return out.filter(s=>s.text.trim());
}
const DEMO_SUBS=[
 {start:0,end:3.5,text:"I have a dream, and I will never give up."},
 {start:4,end:7.5,text:"We need to find the magic door before night."},
 {start:8,end:11.5,text:"Do you understand what I mean, my friend?"},
 {start:12,end:15.5,text:"The hero was brave, but he was also afraid."},
 {start:16,end:19.5,text:"Together we can save the city and the people."},
 {start:20,end:23.5,text:"Wait for me here, I will come back soon."},
 {start:24,end:27.5,text:"This is the beginning of a great adventure."},
 {start:28,end:31.5,text:"She told me a secret about the old king."},
 {start:32,end:35.5,text:"If you believe, anything is possible."},
 {start:36,end:39.5,text:"Thank you for helping me learn a new language."}];

// ---------- library storage (IndexedDB for video blobs) ----------
const DB={
  open(){return new Promise((res,rej)=>{const r=indexedDB.open('lingoflix',1);
    r.onupgradeneeded=()=>r.result.createObjectStore('videos',{keyPath:'id'});
    r.onsuccess=()=>res(r.result);r.onerror=()=>rej(r.error)})},
  async all(){const db=await this.open();return new Promise(res=>{const q=db.transaction('videos').objectStore('videos').getAll();q.onsuccess=()=>res(q.result||[]);q.onerror=()=>res([])})},
  async put(v){const db=await this.open();return new Promise(res=>{const q=db.transaction('videos','readwrite').objectStore('videos').put(v);q.onsuccess=()=>res(true);q.onerror=()=>res(false)})},
  async get(id){const db=await this.open();return new Promise(res=>{const q=db.transaction('videos').objectStore('videos').get(id);q.onsuccess=()=>res(q.result||null);q.onerror=()=>res(null)})},
  async del(id){const db=await this.open();return new Promise(res=>{const q=db.transaction('videos','readwrite').objectStore('videos').delete(id);q.onsuccess=()=>res(true);q.onerror=()=>res(false)})}
};
const Folders={
  base:['🎬 סרטים','📺 סדרות','📰 חדשות','⭐ מועדפים'],
  get(){try{return JSON.parse(localStorage.getItem('lf_folders'))||this.base}catch(e){return this.base}},
  add(name){const a=this.get();if(name&&!a.includes(name)){a.push(name);localStorage.setItem('lf_folders',JSON.stringify(a))}return a}
};
// current selection shared between pages
const Current={
  set(id){localStorage.setItem('lf_current',id||'demo')},
  get(){return localStorage.getItem('lf_current')||'demo'},
  async load(){ // returns {title, subs, blobUrl|null, isDemo}
    const id=this.get();
    if(id==='demo')return{title:'סצנת דוגמה (דמו) — זה לא הסרט שלך',subs:DEMO_SUBS,blobUrl:null,isDemo:true};
    const v=await DB.get(id);
    if(!v)return{title:'סצנת דוגמה (דמו) — זה לא הסרט שלך',subs:DEMO_SUBS,blobUrl:null,isDemo:true};
    return{title:v.title,subs:v.subs||[],blobUrl:v.blob?URL.createObjectURL(v.blob):null,isDemo:false,video:v};
  }
};
function wordPopup(word){
  let p=$('.pop');if(!p){p=document.createElement('div');p.className='pop';document.body.appendChild(p)}
  const clean=word.replace(/[^A-Za-z']/g,'');const tr=translate(clean);
  p.innerHTML=`<div class="word">${esc(clean)}</div><div class="tr">${esc(tr)}</div>
    <div class="row"><button class="btn small orange" id="popSpeak">🔊 שמע</button>
    <button class="btn small" id="popSave">⭐ שמור למילים שלי</button>
    <button class="btn small ghost" id="popClose">סגור</button></div>`;
  p.classList.add('show');
  $('#popSpeak').onclick=()=>speak(clean);
  $('#popSave').onclick=()=>{Words.save(clean,tr);toast('נשמר למילים שלי ⭐');p.classList.remove('show')};
  $('#popClose').onclick=()=>p.classList.remove('show');
}
function clickableSentence(text){
  return text.split(/\s+/).map(w=>`<span class="w" data-w="${esc(w)}">${esc(w)}</span>`).join(' ');
}
document.addEventListener('click',e=>{const w=e.target.closest('.subline .w');if(w){const v=$('video');if(v)v.pause();wordPopup(w.dataset.w)}});
