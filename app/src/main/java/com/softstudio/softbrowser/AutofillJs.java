// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (c) 2026 Razibul Islam
package com.softstudio.softbrowser;

public class AutofillJs {
    public static final String SCRIPT = """
(function(){if(window.__softInstalled)return;window.__softInstalled=true;window.__softEls={};var tc=0;
var RULES=[
['father_bn',/father.*(bangla|bengali)|পিতার নাম.*বাংলা|পিতার নাম/],['mother_bn',/mother.*(bangla|bengali)|মাতার নাম.*বাংলা|মাতার নাম/],
['name_bn',/(applicant|name|candidate).*(bangla|bengali)|বাংলায় নাম|আবেদনকারীর নাম|^নাম$|নাম \\(বাংলা\\)/],
['father_en',/father|পিতা/],['mother_en',/mother|মাতা/],
['care_of',/care.?of|যত্নে|প্রযত্নে/],
['nid',/national.?id|\\bnid\\b|জাতীয় পরিচয়|জাতীয় পরিচয়|পরিচয়পত্র/],
['birth_reg',/birth.?reg|জন্ম নিবন্ধন|জন্মনিবন্ধন/],
['dob_day',/(dob|birth).*(day)|^day$|জন্ম.*দিন/],['dob_month',/(dob|birth).*(month)|^month$|জন্ম.*মাস/],['dob_year',/(dob|birth).*(year)|^year$|জন্ম.*বছর/],
['dob',/date.?of.?birth|\\bdob\\b|birth.?date|জন্ম তারিখ|জন্মতারিখ|জন্ম/],
['mobile',/mobile|phone|contact.?no|cell|মোবাইল|ফোন|যোগাযোগের নম্বর/],
['email',/e-?mail|ইমেইল|ই-মেইল/],
['username',/user.?name|login.?id|ইউজার/],
['gender',/gender|\\bsex\\b|লিঙ্গ/],['religion',/religion|ধর্ম/],
['marital',/marital|বৈবাহিক/],['nationality',/nationality|citizenship|জাতীয়তা|জাতীয়তা|নাগরিকত্ব/],
['quota',/quota|কোটা/],['blood',/blood|রক্ত/],
['height',/height|উচ্চতা/],['weight',/weight|ওজন/],
['division',/division|বিভাগ/],
['post_code',/post.?code|postal|zip|পোস্ট কোড|পোস্টকোড/],
['post_office',/post.?office|ডাকঘর/],
['upazila',/upazila|thana|উপজেলা|থানা/],['district',/district|city|জেলা|শহর/],
['country',/country|দেশ/],
['village',/village|vill|road|house|flat|street|address|গ্রাম|বাড়ি|বাসা|ঠিকানা|সড়ক/],
['ssc_roll',/(ssc|dakhil|secondary).*roll|roll.*(ssc|dakhil)/],
['hsc_roll',/(hsc|alim|higher secondary).*roll|roll.*(hsc|alim)/],
['diploma_roll',/diploma.*roll|roll.*diploma/],
['degree_roll',/(degree|honours|honors|bachelor|masters).*roll|roll.*(degree|honours)/],
['ssc_reg',/(ssc|dakhil).*reg|reg.*(ssc|dakhil)/],
['hsc_reg',/(hsc|alim).*reg|reg.*(hsc|alim)/],
['diploma_reg',/diploma.*reg|reg.*diploma/],
['ssc_result',/(ssc|dakhil).*(result|gpa)|result.*(ssc|dakhil)/],
['hsc_result',/(hsc|alim).*(result|gpa)|result.*(hsc|alim)/],
['diploma_result',/diploma.*(result|cgpa|gpa)|(result|cgpa).*diploma/],
['degree_result',/(degree|honours|honors|bachelor|masters).*(result|cgpa|gpa)/],
['ssc_board',/(ssc|dakhil).*board|board.*(ssc|dakhil)/],
['hsc_board',/(hsc|alim).*board|board.*(hsc|alim)/],
['diploma_board',/diploma.*board|board.*diploma|bteb/],
['degree_board',/university|বিশ্ববিদ্যালয়/],
['ssc_year',/(ssc|dakhil).*(year|passing)/],['hsc_year',/(hsc|alim).*(year|passing)/],
['diploma_year',/diploma.*(year|passing)/],['degree_year',/(degree|honours|honors|bachelor|masters).*(year|passing)/],
['ssc_group',/(ssc|dakhil).*(group|subject|department)/],
['hsc_group',/(hsc|alim).*(group|subject|department)/],
['diploma_subject',/diploma.*(subject|technology|department)|subject.*diploma/],
['degree_subject',/(degree|honours|honors|bachelor|masters).*(subject|department)/],
['ssc_exam',/(ssc|dakhil).*exam|exam.*(ssc|dakhil)|^ssc$|dakhil/],
['hsc_exam',/(hsc|alim).*exam|exam.*(hsc|alim)|^hsc$|alim/],
['diploma_exam',/diploma.*exam|exam.*diploma|^diploma/],
['degree_exam',/degree|honours|honors|bachelor|masters|স্নাতক/],
['edu_roll',/roll/],['edu_reg',/reg(istration)?\\.? ?(no|number)?/],
['edu_result',/result|gpa|cgpa|grade|ফলাফল/],
['edu_board',/board|বোর্ড/],['edu_year',/passing.?year|year.?of.?passing|পাসের বছর/],
['edu_group',/group|subject|department|technology|বিষয়|বিভাগ \\(শিক্ষা\\)/],
['edu_exam',/exam(ination)?|qualification|শিক্ষাগত|পরীক্ষা/],
['duration',/duration|course.?length|মেয়াদ/],
['org',/organi[sz]ation|company|employer|প্রতিষ্ঠান|কোম্পানি/],
['designation',/designation|job.?title|position|পদবি|পদবী|পদ/],
['exp_from',/(experience|job|service).*(from|start)|from.?date|joining|শুরুর তারিখ|যোগদান/],
['exp_to',/(experience|job|service).*(to|end)|to.?date|শেষের তারিখ/],
['exp_desc',/job.?desc|description|responsibilit|কাজের বিবরণ/],
['training',/training|প্রশিক্ষণ/],['language',/language|ভাষা/],
['computer',/computer|ict skill|কম্পিউটার/],
['name_en',/applicant.?name|candidate.?name|full.?name|your.?name|^name$|নাম/]];
var AC={'name':'name_en','given-name':'name_en','family-name':'name_en','email':'email','tel':'mobile','tel-national':'mobile','mobile':'mobile','street-address':'village','address-line1':'village','address-level1':'division','address-level2':'district','postal-code':'post_code','country':'country','country-name':'country','organization':'org','organization-title':'designation','bday':'dob','sex':'gender','username':'username'};
var ADDR={division:1,district:1,upazila:1,post_office:1,post_code:1,village:1};
function labelOf(el){var s='';try{
if(el.id){var l=el.ownerDocument.querySelector('label[for="'+CSS.escape(el.id)+'"]');if(l)s+=' '+l.innerText;}
var p=el.closest('label');if(p)s+=' '+p.innerText;
var td=el.closest('td,th');if(td&&td.previousElementSibling)s+=' '+td.previousElementSibling.innerText;
var tr=el.closest('tr');if(tr&&tr.cells&&tr.cells.length>1&&tr.cells[0]!==td)s+=' '+tr.cells[0].innerText;
var fs=el.closest('fieldset');if(fs){var lg=fs.querySelector('legend');if(lg)s+=' '+lg.innerText;}
var par=el.parentElement;if(par&&par.innerText&&par.innerText.length<140)s+=' '+par.innerText;
var gp=el.parentElement&&el.parentElement.parentElement;
if(gp&&gp.innerText&&gp.innerText.length<140)s+=' '+gp.innerText;
// Div-row forms: the label is a previous sibling of an ancestor.
var node=el;
for(var i=0;i<5&&node;i++){var prev=node.previousElementSibling;
if(prev&&prev.innerText&&prev.innerText.length<120)s+=' '+prev.innerText;
node=node.parentElement;}}catch(e){}
return ((el.name||'')+' '+(el.id||'')+' '+(el.placeholder||'')+' '+(el.getAttribute&&el.getAttribute('aria-label')||'')+' '+(el.title||'')+' '+s).toLowerCase();}
function keyOf(el){try{
var ac=(el.getAttribute&&el.getAttribute('autocomplete')||'').toLowerCase().trim();
if(ac&&AC[ac])return AC[ac];
var t=labelOf(el);
for(var i=0;i<RULES.length;i++){if(RULES[i][1].test(t)){var k=RULES[i][0];
if(ADDR[k]){if(/present|বর্তমান/.test(t))return 'pres_'+k;if(/permanent|স্থায়ী|স্থায়ী/.test(t))return 'perm_'+k;}
return k;}}
return null;}catch(e){return null;}}
function sensitive(el){var t=((el.type||'')+' '+labelOf(el)+' '+(el.getAttribute&&el.getAttribute('autocomplete')||'')).toLowerCase();
return /password|passwd|captcha|\\botp\\b|one.?time|verification.?code|security.?code|card.?number|credit.?card|debit.?card|cvv|cvc|pin.?code|transaction/.test(t);}
function fieldValue(el){var type=(el.type||'text').toLowerCase();
if(el.tagName==='SELECT'){var o=el.options[el.selectedIndex];return o?o.text.trim():'';}
if(type==='radio'||type==='checkbox')return el.checked?String(el.value||'').trim():'';
return String(el.value||'').trim();}
function allFields(root){var out=[];
try{root.querySelectorAll('input,select,textarea').forEach(function(el){out.push(el);});}catch(e){}
try{root.querySelectorAll('*').forEach(function(n){
if(n.shadowRoot)allFields(n.shadowRoot).forEach(function(el){out.push(el);});
if(n.tagName==='IFRAME'){try{if(n.contentDocument)allFields(n.contentDocument).forEach(function(el){out.push(el);});}catch(e){}}});}catch(e){}
return out;}
function collect(scope){var out={};var els=allFields(scope||document);
els.forEach(function(el){try{var type=(el.type||'text').toLowerCase();
if(['hidden','password','file','submit','button','reset','image'].indexOf(type)>=0)return;
if(type==='password'){captureLogin(el.closest?el.closest('form'):null);return;}
if(sensitive(el))return;var v=fieldValue(el);if(!v||v.length<2)return;
if(/^(select|choose|--|please)/i.test(v))return;
var key=keyOf(el)||(el.name||el.id||'');if(!key)return;
out[key]=v;
if(key.indexOf('pres_')===0||key.indexOf('perm_')===0){var g=key.substring(5);if(!out[g])out[g]=v;}
}catch(e){}});
if(out.dob_day&&out.dob_month&&out.dob_year){
var dd=('0'+out.dob_day).slice(-2),mm=out.dob_month;
var months={january:'01',february:'02',march:'03',april:'04',may:'05',june:'06',july:'07',august:'08',september:'09',october:'10',november:'11',december:'12',jan:'01',feb:'02',mar:'03',apr:'04',jun:'06',jul:'07',aug:'08',sep:'09',oct:'10',nov:'11',dec:'12'};
mm=months[String(mm).toLowerCase()]||('0'+mm).slice(-2);
out.dob=dd+'-'+mm+'-'+out.dob_year;}
delete out.dob_day;delete out.dob_month;delete out.dob_year;
return out;}
function captureForm(form){try{var out=collect(form||document);
if(Object.keys(out).length)SoftBridge.saveForm(JSON.stringify(out));}catch(e){}}
function setVal(el,v){window.__softFilling=true;try{
var proto=el.tagName==='TEXTAREA'?HTMLTextAreaElement.prototype:HTMLInputElement.prototype;
var d=Object.getOwnPropertyDescriptor(proto,'value');
if(d&&d.set)d.set.call(el,v);else el.value=v;
el.dispatchEvent(new Event('input',{bubbles:true}));
el.dispatchEvent(new Event('change',{bubbles:true}));
el.dispatchEvent(new KeyboardEvent('keyup',{bubbles:true}));}catch(e){try{el.value=v;}catch(e2){}}
window.__softFilling=false;try{el.dataset.softPrev=el.value;}catch(e){}}
function normTxt(s){return String(s||'').toLowerCase().replace(/[^a-z0-9\\u0980-\\u09FF]/g,'');}
function fillEl(el,v){if(!v)return;window.__softFilling=true;try{
if(el.tagName==='SELECT'){var lv=normTxt(v);var best=-1;
for(var i=0;i<el.options.length;i++){var o=el.options[i];
var ov=normTxt(o.value),ot=normTxt(o.text);
if(ov===lv||ot===lv){best=i;break;}
if(lv.length>2&&(ot.indexOf(lv)>=0||lv.indexOf(ot)>=0)&&ot.length>2)best=i;}
if(best>=0){el.selectedIndex=best;
el.dispatchEvent(new Event('input',{bubbles:true}));
el.dispatchEvent(new Event('change',{bubbles:true}));}
window.__softFilling=false;try{el.dataset.softPrev=fieldValue(el);}catch(e){}return;}
if(el.type==='radio'||el.type==='checkbox'){
var lab=labelOf(el);
if(normTxt(el.value)===normTxt(v)||lab.indexOf(String(v).toLowerCase())>=0){
el.checked=true;el.dispatchEvent(new Event('click',{bubbles:true}));
el.dispatchEvent(new Event('change',{bubbles:true}));}
window.__softFilling=false;return;}
if(el.type==='date'){var m=String(v).match(/(\\d{2})[-\\/](\\d{2})[-\\/](\\d{4})/);if(m)v=m[3]+'-'+m[2]+'-'+m[1];}
else{var ph=(el.placeholder||'').toUpperCase();
var dm=String(v).match(/^(\\d{1,2})[-\\/](\\d{1,2})[-\\/](\\d{4})$/);
if(dm&&ph.indexOf('MM/DD')>=0)v=('0'+dm[2]).slice(-2)+'/'+('0'+dm[1]).slice(-2)+'/'+dm[3];
else if(dm&&ph.indexOf('DD/MM')>=0)v=('0'+dm[1]).slice(-2)+'/'+('0'+dm[2]).slice(-2)+'/'+dm[3];}
setVal(el,v);}catch(e){window.__softFilling=false;}}
window.__softFill=function(token,v){var el=window.__softEls[token];if(el){fillEl(el,v);try{el.dataset.softFilled='1';}catch(e){}}};
function valsFor(prof,key){if(prof[key]&&prof[key].length)return prof[key];
if(key.indexOf('pres_')===0||key.indexOf('perm_')===0){var g=key.substring(5);if(prof[g])return prof[g];}
if(key==='dob_day'||key==='dob_month'||key==='dob_year'){
var dob=prof.dob&&prof.dob[0];if(!dob)return null;
var m=String(dob).match(/(\\d{1,2})[-\\/](\\d{1,2})[-\\/](\\d{4})/);if(!m)return null;
if(key==='dob_day')return [String(parseInt(m[1],10)),m[1]];
if(key==='dob_month')return [String(parseInt(m[2],10)),m[2],
['January','February','March','April','May','June','July','August','September','October','November','December'][parseInt(m[2],10)-1]];
return [m[3]];}
if(key.indexOf('edu_')===0){var suf=key.substring(4);
var order=['diploma_','ssc_','hsc_','degree_'];
for(var i=0;i<order.length;i++){if(prof[order[i]+suf])return prof[order[i]+suf];}}
if(key==='district'&&prof.pres_district)return prof.pres_district;
if(key==='village'&&prof.pres_village)return prof.pres_village;
return null;}
function fillLogin(){try{var lg=JSON.parse(SoftBridge.getLoginJson(location.hostname));
if(!lg||!lg.password)return 0;var n=0;
allFields(document).forEach(function(el){var type=(el.type||'').toLowerCase();
if(type==='password'&&!el.value){setVal(el,lg.password);n++;}
else if(lg.username&&(keyOf(el)==='username'||keyOf(el)==='email')&&!el.value){setVal(el,lg.username);n++;}});
return n;}catch(e){return 0;}}
function captureLogin(scope){try{var els=allFields(scope||document);var pw=null,user='';
els.forEach(function(el){var type=(el.type||'').toLowerCase();
if(type==='password'&&el.value)pw=el.value;});
if(!pw)return;
els.forEach(function(el){var type=(el.type||'').toLowerCase();
if(type==='password'||type==='hidden')return;
var k=keyOf(el);var v=fieldValue(el);
if(v&&(k==='username'||k==='email'||k==='mobile'))user=v;});
SoftBridge.saveLogin(location.hostname,user,pw);}catch(e){}}
window.__softAutofill=function(force,profArg){var prof=profArg;if(!prof){try{prof=JSON.parse(SoftBridge.getProfileJson());}catch(e){prof={};}}
fillLogin();
if(!prof||!Object.keys(prof).length)return 0;
var filled=0;
allFields(document).forEach(function(el){try{var type=(el.type||'text').toLowerCase();
if(['hidden','password','file','submit','button','reset','image'].indexOf(type)>=0)return;
if(el.disabled||el.readOnly||sensitive(el))return;
if(!force&&el.dataset&&el.dataset.softFilled)return;
if(!force&&el.value&&type!=='radio'&&type!=='checkbox'&&el.tagName!=='SELECT')return;
var key=keyOf(el);if(!key)return;
var vals=valsFor(prof,key);if(!vals||!vals.length)return;
if(type==='radio'||type==='checkbox'){vals.forEach(function(v){fillEl(el,v);});
try{el.dataset.softFilled='1';}catch(e){}filled++;return;}
if(el.tagName==='SELECT'){fillEl(el,vals[0]);
try{el.dataset.softFilled='1';}catch(e){}filled++;return;}
if(vals.length===1||force){fillEl(el,vals[0]);try{el.dataset.softFilled='1';}catch(e){}filled++;}
else{var token='t'+(++tc);window.__softEls[token]=el;
SoftBridge.requestChoice(token,labelOf(el).slice(0,60),JSON.stringify(vals));filled++;}
}catch(e){}});
return filled;};
document.addEventListener('focusin',function(e){var el=e.target;
if(el&&el.tagName&&el.dataset&&el.dataset.softPrev===undefined)el.dataset.softPrev=fieldValue(el);},true);
var inputTimer=null;
document.addEventListener('input',function(e){if(window.__softFilling)return;
try{if(SoftBridge.hasProfile&&SoftBridge.hasProfile())return;}catch(err){}
clearTimeout(inputTimer);
inputTimer=setTimeout(function(){try{
var out=collect(document);
if(Object.keys(out).length)SoftBridge.detectForm(JSON.stringify(out),'','','');
}catch(err){}},1200);},true);
document.addEventListener('change',function(e){if(window.__softFilling)return;var el=e.target;
if(!el||!el.tagName)return;
var type=(el.type||'').toLowerCase();
if(type==='password'||type==='file'||type==='hidden')return;
if(type==='password'){captureLogin(el.closest?el.closest('form'):null);return;}
if(sensitive(el))return;var v=fieldValue(el);if(!v||v.length<2)return;
var key=keyOf(el)||(el.name||el.id||'');
try{var out=collect(document);
SoftBridge.detectForm(JSON.stringify(out),key,el.dataset.softPrev||'',v);}catch(err){
if(key)SoftBridge.updateField(key,el.dataset.softPrev||'',v);}
try{el.dataset.softPrev=v;}catch(err){}},true);
document.addEventListener('submit',function(e){captureLogin(e.target);captureForm(e.target);},true);
// Photo/signature requirement detection: read the text around the
// upload field (label, table row, nearby notes) and parse the
// required dimensions / max file size / format the site asks for,
// e.g. "300x300", "300*80", "width 300 height 80", "max 100 KB",
// "ছবি ৩০০x৩০০, সর্বোচ্চ ১০০ KB, JPG".
function bnDigits(s){var m={'০':'0','১':'1','২':'2','৩':'3','৪':'4','৫':'5','৬':'6','৭':'7','৮':'8','৯':'9'};
return String(s||'').replace(/[০-৯]/g,function(c){return m[c];});}
function fileSpec(el){try{
var ctx=labelOf(el);
var node=el;
for(var i=0;i<5&&node;i++){node=node.parentElement;
if(node&&node.innerText&&node.innerText.length<600)ctx+=' '+node.innerText;}
var sib=el.parentElement;
if(sib){var n=sib.nextElementSibling;
if(n&&n.innerText&&n.innerText.length<300)ctx+=' '+n.innerText;
n=sib.previousElementSibling;
if(n&&n.innerText&&n.innerText.length<300)ctx+=' '+n.innerText;}
ctx=bnDigits(ctx).toLowerCase();
var kind=/signature|স্বাক্ষর|sign\\b/.test(ctx)?'signature'
:(/photo|ছবি|picture|image|avatar|profile pic/.test(ctx)?'photo':'');
var w=0,h=0,maxKB=0,fmt='';
var dm=ctx.match(/(\\d{2,4})\\s*[x×*]\\s*(\\d{2,4})/);
if(dm){w=parseInt(dm[1],10);h=parseInt(dm[2],10);}
if(!w){var wm=ctx.match(/(?:width|প্রস্থ)\\D{0,12}(\\d{2,4})/);
var hm=ctx.match(/(?:height|উচ্চতা)\\D{0,12}(\\d{2,4})/);
if(wm&&hm){w=parseInt(wm[1],10);h=parseInt(hm[1],10);}}
if(w<20||w>4000||h<20||h>4000){w=0;h=0;}
var km=ctx.match(/(?:max(?:imum)?|not more than|less than|within|up to|সর্বোচ্চ|অনূর্ধ্ব|বেশি নয়|এর মধ্যে)\\D{0,20}?(\\d{1,5})\\s*(kb|mb|কিলোবাইট|মেগাবাইট)/);
if(!km)km=ctx.match(/(\\d{1,5})\\s*(kb|mb|কিলোবাইট|মেগাবাইট)\\D{0,20}?(?:max|maximum|সর্বোচ্চ|বেশি নয়|এর বেশি|not more)/);
if(!km){var rm=ctx.match(/(\\d{1,5})\\s*(?:kb|কিলোবাইট)\\s*(?:to|-|–|থেকে)\\s*(\\d{1,5})\\s*(kb|mb|কিলোবাইট|মেগাবাইট)/);
if(rm)km=[rm[0],rm[2],rm[3]];}
if(km){maxKB=parseInt(km[1],10);
if(/mb|মেগাবাইট/.test(km[2]))maxKB=maxKB*1024;
if(maxKB<5||maxKB>51200)maxKB=0;}
var accept=((el.getAttribute&&el.getAttribute('accept'))||'').toLowerCase();
if(/png/.test(ctx)||/\\.png|image\\/png/.test(accept))fmt='png';
if(/jpe?g/.test(ctx)||/\\.jpe?g|image\\/jpe?g/.test(accept))fmt='jpg';
return JSON.stringify({kind:kind,w:w,h:h,maxKB:maxKB,format:fmt,
accept:accept,label:labelOf(el).slice(0,120)});
}catch(e){return '{}';}}
document.addEventListener('click',function(e){var el=e.target;
if(el&&el.tagName==='INPUT'&&el.type==='file'){
try{SoftBridge.fileField(labelOf(el),fileSpec(el));}
catch(err){SoftBridge.fileField(labelOf(el));}
return;}
var b=el&&el.closest?el.closest('button,input[type=submit],input[type=button]'):null;
if(b){var bt=(b.type||'').toLowerCase();var txt=((b.innerText||b.value||'')+'').toLowerCase();
if(bt==='submit'||/submit|save|next|continue|apply|register|confirm|সাবমিট|সংরক্ষণ|পরবর্তী|আবেদন/.test(txt))
captureLogin(b.closest?b.closest('form'):null);captureForm(b.closest?b.closest('form'):null);}},true);
setTimeout(function(){window.__softAutofill(false);},600);
var moTimer=null;
try{var mo=new MutationObserver(function(){clearTimeout(moTimer);
moTimer=setTimeout(function(){window.__softAutofill(false);},800);});
mo.observe(document.documentElement,{childList:true,subtree:true});
setTimeout(function(){mo.disconnect();},60000);}catch(e){}
})();

""";
}
