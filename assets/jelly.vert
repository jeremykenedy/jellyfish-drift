attribute vec4 data;
uniform mat4 model,viewProjection;
uniform float time,phase,species,length,current,pulse;
varying vec3 norm,local;
varying vec3 tex;
void main(){
 float u=data.x,v=data.y,mode=data.z,index=data.w;
 float beat=pow(.5+.5*sin(time*1.7+phase),3.);
 float squeeze=1.-pulse*.12*beat;
 vec3 p,n;
 if(mode<.5){
  float angle=u*6.2831853, theta=v*1.69;
  float radial=sin(theta)*squeeze*(1.+.018*cos(angle*24.));
  float fold=pow(v,8.)*.04*sin(angle*28.+time*1.7+phase);
  p=vec3(cos(angle)*(radial+fold),cos(theta)*((species<.5?.42:.68)+beat*.1),sin(angle)*(radial+fold));
  n=normalize(vec3(cos(angle)*sin(theta),cos(theta)*1.5,sin(angle)*sin(theta)));
 }else{
  float strands=mode<1.5?16.:4.;
  float angle=index/strands*6.2831853;
  float radius=mode<1.5?.83:.19;
  float sway=sin(time*.74+phase+v*6.2+index*.57)*pow(v,1.3)*(.16+current*.5);
  float curl=sin(v*16.-time*.9+index)*.08*v;
  float width=mode<1.5?.018*(1.-v*.84):.11*(1.-v*.86)*(1.+.5*sin(v*32.-time));
  p=vec3(cos(angle)*radius*squeeze+sway+(u-.5)*width,-.03-v*length*(mode<1.5?2.4:1.6),sin(angle)*radius*squeeze+cos(v*8.-time*.5+index)*.1*v);
  if(mode>1.5){p.x+=cos(v*12.+index+time*.5)*.11*v;p.z+=sin(v*12.+index+time*.5)*.11*v;}
  if(mode<1.5){p.x+=(cos(u*6.2831853)-(u-.5))*width;p.z+=sin(u*6.2831853)*width;}
  n=normalize(vec3(cos(u*6.2831853),.12,sin(u*6.2831853)));
 }
 local=p;tex=vec3(u,v,mode);norm=normalize((model*vec4(n,0.)).xyz);
 gl_Position=viewProjection*model*vec4(p,1.);
}
