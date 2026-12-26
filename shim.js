(()=>{
const n=window.SchoolKhataNative;if(!n)return;
const save=a=>{fetch(a.href).then(r=>r.blob()).then(b=>{const f=new FileReader();f.onload=()=>n.saveFile(a.download||'file',String(f.result).split(',')[1]||'',(b.type||'application/octet-stream').split(';')[0]);f.readAsDataURL(b)})};
const isFile=a=>a&&a.hasAttribute('download')&&/^(blob|data):/.test(a.href);
const click=HTMLAnchorElement.prototype.click;
HTMLAnchorElement.prototype.click=function(){if(isFile(this))return save(this);click.call(this)};
document.addEventListener('click',e=>{const a=e.target.closest&&e.target.closest('a');if(isFile(a)){e.preventDefault();save(a)}},true);
window.print=()=>{dispatchEvent(new Event('beforeprint'));n.printHtml(JSON.stringify({html:'<!doctype html>'+document.documentElement.outerHTML,filename:document.title}));dispatchEvent(new Event('afterprint'))};
})();
