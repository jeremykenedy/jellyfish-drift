precision highp float;
varying vec2 uv;
uniform float time, aspect, brightness, water, rays, particles, shade;
float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
void main(){
 vec2 p=uv;vec3 deep=vec3(.004,.025,.065),top=vec3(.035,.29,.39);
 if(water>.5&&water<1.5){deep=vec3(.003,.06,.075);top=vec3(.045,.35,.31);}
 if(water>1.5){deep=vec3(.005,.012,.05);top=vec3(.08,.15,.32);}
 vec3 c=mix(deep,top,pow(p.y,1.8));
 float shaft=0.;for(int i=0;i<6;i++){
 float k=float(i),x=p.x+(1.-p.y)*(.3+.08*sin(k))+sin(time*.055+k)*.025;
 shaft+=pow(max(0.,sin(x*27.+k*2.4)),20.)*(.5+.5*sin(k+time*.08));}
 c+=vec3(.12,.29,.33)*shaft*rays*pow(p.y,2.2)*.28;
 vec2 cell=p*vec2(90.*aspect,90.);cell.y+=time*.48;
 vec2 ip=floor(cell);vec2 fp=fract(cell)-.5;
 float h=hash(ip);float speck=1.-smoothstep(.015,.08,length(fp));
 c+=vec3(.28,.52,.56)*speck*step(1.-particles*.00008,h)*(.3+.7*p.y);
 c*=1.-shade*smoothstep(.18,.85,length((p-.5)*vec2(1.,.8)));
 gl_FragColor=vec4(c*brightness,1.);
}
