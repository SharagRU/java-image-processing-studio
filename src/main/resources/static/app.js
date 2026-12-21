const fileInput=document.getElementById('file'), preview=document.getElementById('preview'), empty=document.querySelector('.empty');
const canvas=document.getElementById('canvas'), message=document.getElementById('message'), info=document.getElementById('imageInfo');
let originalFile=null, currentUrl=null, currentBlob=null, currentName='processed.png', pendingOp=null;
function setImage(url){if(currentUrl)URL.revokeObjectURL(currentUrl);currentUrl=url;preview.src=url;preview.style.display='block';empty.style.display='none';}
fileInput.addEventListener('change',e=>{const f=e.target.files[0];if(!f)return;if(!f.type.startsWith('image/')){alert('Please choose an image file.');return;}originalFile=f;currentBlob=f;setImage(URL.createObjectURL(f));info.textContent=`${f.name} · ${(f.size/1024).toFixed(0)} KB`;message.textContent='Original image loaded';});
canvas.addEventListener('dragover',e=>{e.preventDefault();canvas.style.borderColor='#779d42';});
canvas.addEventListener('dragleave',()=>canvas.style.borderColor='');
canvas.addEventListener('drop',e=>{e.preventDefault();canvas.style.borderColor='';const f=e.dataTransfer.files[0];if(f){fileInput.files=e.dataTransfer.files;fileInput.dispatchEvent(new Event('change'));}});
const modal=document.getElementById('modal'), fields=document.getElementById('modalFields'), title=document.getElementById('modalTitle');
function field(label,html){return `<label class="field">${label}${html}</label>`;}
function openOperation(op){
 if(!originalFile){alert('Upload an image first.');return;} pendingOp=op;
 const names={grayscale:'Convert to grayscale',clockwise:'Rotate 90° clockwise',anticlockwise:'Rotate 90° anticlockwise',brightness:'Adjust brightness',flip:'Flip image',blur:'Blur image',crop:'Crop image',edges:'Boundary detection',invert:'Invert colors',custom:'Custom 3 × 3 filter'};
 title.textContent=names[op];fields.innerHTML='';
 if(op==='brightness')fields.innerHTML=field('Brightness · -100 to +100','<input id="brightness" type="range" min="-100" max="100" value="25" oninput="this.nextElementSibling.textContent=this.value"><small>25</small>');
 if(op==='flip')fields.innerHTML=field('Direction','<select id="flip"><option value="horizontal">Horizontal</option><option value="vertical">Vertical</option></select>');
 if(op==='crop')fields.innerHTML=['x','y','width','height'].map((v,i)=>field(v,`<input id="${v}" type="number" min="${i<2?0:1}" value="${i===2?Math.min(300,preview.naturalWidth||300):i===3?Math.min(300,preview.naturalHeight||300):0}">`)).join('')+'<small>Coordinates are measured in pixels from the top-left corner.</small>';
 if(op==='custom'){fields.innerHTML='<p style="font-size:12px;color:#718078">Enter a 3×3 convolution matrix. Example: sharpen filter.</p><div class="kernel">'+[0,-1,0,-1,5,-1,0,-1,0].map((v,i)=>`<input id="k${i}" type="number" step="0.1" value="${v}">`).join('')+'</div>';}
 modal.classList.add('open');
}
document.querySelectorAll('[data-op]').forEach(b=>b.addEventListener('click',()=>openOperation(b.dataset.op)));
document.getElementById('close').onclick=()=>modal.classList.remove('open');
modal.addEventListener('click',e=>{if(e.target===modal)modal.classList.remove('open');});
document.getElementById('apply').onclick=async()=>{
 if(!originalFile)return;
 const data=new FormData();data.append('image',currentBlob, 'current-image');data.append('operation',pendingOp);
 if(pendingOp==='brightness')data.append('brightness',document.getElementById('brightness').value);
 if(pendingOp==='flip')data.append('flip',document.getElementById('flip').value);
 if(pendingOp==='crop')for(const k of ['x','y','width','height'])data.append(k,document.getElementById(k).value);
 if(pendingOp==='custom')data.append('kernel',JSON.stringify(Array.from({length:9},(_,i)=>Number(document.getElementById('k'+i).value))));
 message.textContent='Processing with Java…';document.getElementById('apply').disabled=true;
 try{const res=await fetch('/api/process',{method:'POST',body:data});if(!res.ok)throw new Error('Processing failed. Check your crop values or filter.');const blob=await res.blob();currentBlob=blob;setImage(URL.createObjectURL(blob));currentName=`${pendingOp}-processed.png`;message.textContent=`Applied: ${pendingOp}`;modal.classList.remove('open');}
 catch(err){message.textContent=err.message;alert(err.message);}
 finally{document.getElementById('apply').disabled=false;}
};
document.getElementById('save').onclick=()=>{if(!currentUrl){alert('Upload an image first.');return;}const a=document.createElement('a');a.href=currentUrl;a.download=currentName;a.click();message.textContent='Image download started';};
document.getElementById('restore').onclick=()=>{if(!originalFile){alert('Upload an image first.');return;}currentBlob=originalFile;setImage(URL.createObjectURL(originalFile));currentName=originalFile.name;message.textContent='Original image restored';};
