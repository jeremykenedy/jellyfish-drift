precision highp float;
uniform float time,species,opacity,phase;
uniform vec3 color;
varying vec3 norm,local,tex;
void main(){
 float facing=abs(dot(normalize(norm),vec3(0.,.12,1.)));
 float edge=pow(1.-facing,2.8);
 vec3 c=color;float alpha;
 if(tex.z<.5){
  float veins=pow(max(0.,cos(tex.x*6.2831853*24.+sin(tex.y*12.)*.2)),22.);
  float rim=exp(-pow((tex.y-.92)*56.,2.));
  float canals=exp(-pow((tex.y-.49)*30.,2.));
  float organs=0.;for(int i=0;i<4;i++){
   float a=float(i)*1.5707963+.785;
   organs+=exp(-dot(local.xz-vec2(cos(a),sin(a))*.28,local.xz-vec2(cos(a),sin(a))*.28)*180.);
  }
  if(species>1.5)c=mix(c,vec3(.65,.28,.66),pow(max(0.,cos(tex.x*6.2831853*12.)),12.)*.75);
  float flesh=.65+.45*facing+.30*edge;
  c*=flesh; c+=color*(veins*.18+rim*.55+organs*.25+canals*.1);
  alpha=(.32+.46*facing+.25*edge+.15*veins+.3*rim+.17*organs)*opacity;
 }else{
  float center=1.-abs(tex.x*2.-1.);
  c*=.35+.65*center;alpha=(tex.z<1.5?.6:.65)*opacity*(1.-tex.y*.75);
 }
 gl_FragColor=vec4(c,clamp(alpha,.015,.86));
}
