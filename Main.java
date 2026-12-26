package local.lamp.remote;
import android.app.*;
import android.content.*;
import android.hardware.ConsumerIrManager;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;



public class Main extends Activity {
 final int bg=0xff102125, card=0xff20363b, ink=0xfff4f7ed, soft=0xffb1c9c6, gold=0xffffd58b, mint=0xff9fe2ca;
 static class Remote {
  final String name,model;
  final String[] labels,codes;
  Remote(String name,String model,String[] labels,String[] codes){
   this.name=name;this.model=model;this.labels=labels;this.codes=codes;
  }
 }
 final Remote[] remotes={
  new Remote("四季沐歌吸顶灯","LT-LED065-1A",
    new String[]{"开 / 关","夜灯","亮度  +","亮度  −","色温  +","色温  −"},
    new String[]{"807F01FE","807F05FA","00FF40BF","00FF19E6","807F02FD","807F03FC"})
 };
 ConsumerIrManager ir;
 int pos;
 boolean ready,busy;
 TextView status;
 LinearLayout page;
 int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
 LinearLayout row(){
  LinearLayout r=new LinearLayout(this);
  page.addView(r,-1,-2);return r;
 }
 TextView item(LinearLayout r,String label,int size,int color,int fill,int h,Runnable action){
  TextView v=new TextView(this);v.setText(label);v.setTextSize(size);v.setTextColor(color);
  v.setGravity(Gravity.CENTER);v.setPadding(dp(5),dp(3),dp(5),dp(3));
  v.setMinHeight(dp(h));
  GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(18));v.setBackground(d);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);int m=dp(4);p.setMargins(m,m,m,m);r.addView(v,p);
  if(action!=null){v.setOnClickListener(x->action.run());v.setFocusable(true);v.setOnTouchListener((x,e)->{x.setAlpha(e.getAction()==0?.65f:1f);return false;});}
  return v;
 }
 TextView line(String s,int size,int c){return item(row(),s,size,c,0,22,null);}
 void button(LinearLayout r,String s,Runnable a){item(r,s,15,ink,card,50,a);}
 public void onCreate(android.os.Bundle state){
  super.onCreate(state);
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
  show(state==null?-1:state.getInt("screen",-1));
 }
 protected void onSaveInstanceState(android.os.Bundle state){
  super.onSaveInstanceState(state);state.putInt("screen",pos);
 }
 public void onBackPressed(){if(pos>=0)show(-1);else super.onBackPressed();}
 void show(int index){
  stopRepeat();pos=index;
  ready=false;
  try{
   ir=(ConsumerIrManager)getSystemService(CONSUMER_IR_SERVICE);
   ready=ir!=null&&ir.hasIrEmitter();
  }catch(RuntimeException ignored){}
  ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(bg);
  page=new LinearLayout(this);page.setOrientation(1);
  int edge=Math.max(dp(18),(getResources().getDisplayMetrics().widthPixels-dp(480))/2);
  page.setPadding(edge,dp(26),edge,dp(28));scroll.addView(page);
  setContentView(scroll);
  String info=ready?"●  红外发射器可用":"系统未提供可用的红外发射器";
  if(index<0){
   line("专用遥控器",29,ink);
   line(info,14,ready?mint:gold);
   item(row(),"我的设备  ·  "+remotes.length,16,soft,0,66,null).setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
   for(int i=0;i<remotes.length;i++){
    final int id=i;Remote remote=remotes[i];
    TextView tile=item(row(),remote.name+"\n"+remote.model,19,ink,card,114,()->show(id));
    tile.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
    tile.setPadding(dp(16),dp(12),dp(18),dp(12));tile.setLineSpacing(dp(5),1);
    tile.setCompoundDrawablePadding(dp(10));
    tile.setCompoundDrawablesWithIntrinsicBounds(getResources().getIdentifier("lamp","drawable",getPackageName()),0,android.R.drawable.ic_media_play,0);
   }
   return;
  }
  Remote remote=remotes[index];
  item(row(),"‹  返回我的设备",16,mint,0,48,()->show(-1)).setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
  line(remote.name,27,ink);line(remote.model,15,soft);
  line(info,14,ready?mint:gold);
  for(int i=0;i<remote.labels.length;i+=2){
   LinearLayout r=row();
   for(int j=i;j<Math.min(i+2,remote.labels.length);j++){
    final int k=j;
    TextView key=item(r,remote.labels[k],20,k<2?bg:ink,k==0?gold:k==1?mint:card,86,()->send(k));
    if(k>=2)bindRepeat(key,k);
   }
  }
  status=line("手机顶部对准灯具",15,gold);
  line("亮度和色温可轻点微调，长按连续调节",14,soft);
 }
 static int[] pattern(String s){
  if(s.contains(",")){
   String[] parts=s.split(",");int[] p=new int[parts.length];
   for(int i=0;i<p.length;i++)p[i]=Integer.parseInt(parts[i]);return p;
  }
  int[] p=new int[67];p[0]=9000;p[1]=4500;int n=2;
  for(int j=0;j<8;j+=2){
   int b=Integer.parseInt(s.substring(j,j+2),16);
   for(int k=0;k<8;k++){p[n++]=560;p[n++]=(b&(1<<k))==0?560:1690;}
  }
  p[n]=560;return p;
 }
 final android.os.Handler timer=new android.os.Handler(android.os.Looper.getMainLooper());
 View held;
 int active;
 final Runnable repeat=new Runnable(){
  public void run(){
   if(held==null)return;
   send(active);
   timer.postDelayed(this,150);
  }
 };
 void stopRepeat(){
  timer.removeCallbacks(repeat);
  if(held!=null)held.setAlpha(1f);
  held=null;
 }
 protected void onPause(){stopRepeat();super.onPause();}
 public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(!focus)stopRepeat();}
 void bindRepeat(TextView key,int k){
  key.setOnTouchListener((v,e)->{
   int action=e.getActionMasked();
   if(action==MotionEvent.ACTION_DOWN){
    stopRepeat();
    held=v;active=k;v.setAlpha(.65f);
    v.performClick();
    if(ready)timer.postDelayed(repeat,380);
   }else if(held==v&&(action!=MotionEvent.ACTION_MOVE||e.getX()<0||e.getX()>=v.getWidth()||e.getY()<0||e.getY()>=v.getHeight())){
    stopRepeat();
   }
   return true;
  });
 }
 void send(int k){
  if(busy||pos<0)return;String s=remotes[pos].codes[k];
  if(!ready){status.setText("系统未提供可用的红外发射器");return;}
  String keyName=remotes[pos].labels[k];
  busy=true;TextView target=status;target.setText("正在发射…");
  new Thread(()->{
   String result;
   try{ir.transmit(38000,pattern(s));result="已发送 "+keyName+"";}
   catch(RuntimeException e){result="发射失败  "+e.getClass().getSimpleName();}
   final String msg=result;runOnUiThread(()->{busy=false;if(msg.startsWith("发射失败"))stopRepeat();target.setText(msg);});
  }).start();
 }
}
