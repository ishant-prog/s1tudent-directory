const fs=require('fs'), assert=require('assert')
let data=[], calls=[]
const element=()=>({classList:{toggle(){}},addEventListener(){},focus(){},insertRow(){return this},insertCell(){return this},append(){},replaceChildren(){},reset(){}})
const elements={}
global.document={querySelector(k){return elements[k]??=element()},createElement:element}
global.window={confirm:()=>true}
global.FormData=class {constructor(f){return Object.entries(f.elements).map(([k,v])=>[k,v.value])}}
global.fetch=async (url,{method='GET',body}={})=>{
 calls.push(method)
 if(method==='POST')data=[{id:1,...JSON.parse(body)}]
 if(method==='PUT'){assert.equal(url,'/api/students/1');data[0]={id:1,...JSON.parse(body)}}
 if(method==='DELETE')data=[]
 return {status:method==='DELETE'?204:200,ok:true,text:async()=>JSON.stringify(data)}
}
eval(fs.readFileSync('src/main/resources/static/app.js','utf8')+`
setImmediate(async()=>{
form.elements={name:element(),email:element(),course:element()}
form.elements.name.value='Test'
const e={preventDefault(){}}
await addItem(e);assert.equal(data[0].name,'Test')
search.value='none';renderItems(records);assert.equal(document.querySelector('#count').textContent,'(0)');search.value='test';renderItems(records);assert.equal(document.querySelector('#count').textContent,'(1)');selectStudent(data[0]);cancel.onclick();assert.equal(editing,null)
selectStudent(data[0]);form.elements.course.value='Java';await addItem(e);assert.equal(data[0].course,'Java')
await deleteItem(1);assert.equal(data.length,0);console.log(calls)
})`)
