package com.vietnhat.globallanguage;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.util.*;
import java.lang.reflect.*;

public class MainActivity extends Activity {
 private static final String PERM="android.permission.CHANGE_CONFIGURATION";
 private static final String CMD="adb shell pm grant com.vietnhat.globallanguage android.permission.CHANGE_CONFIGURATION";
 private TextView status; private LinearLayout list; private EditText search; private Locale selected;
 private final ArrayList<Locale> locales=new ArrayList<>();
 private String current(){return android.content.res.Resources.getSystem().getConfiguration().getLocales().toLanguageTags();}
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setPadding(0,dp(8),0,dp(8));return t;}
 private void button(LinearLayout parent,String s,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setOnClickListener(v->action.run());parent.addView(b);}
 @Override public void onCreate(Bundle state){super.onCreate(state);
  getWindow().setStatusBarColor(0xffbd4500);getWindow().setNavigationBarColor(0xffbd4500);
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(32),dp(16),dp(28));setContentView(root);
  TextView title=label("Xiaomi Global Language V4",24);title.setTextColor(0xffbd4500);root.addView(title);
  root.addView(label(Build.MANUFACTURER+" • "+Build.MODEL+" • Android "+Build.VERSION.RELEASE,14));
  status=label("",14);root.addView(status);
  button(root,"Kết nối / cấp quyền Shizuku",()->{try{if(!rikka.shizuku.Shizuku.pingBinder()){toast("Hãy khởi động Shizuku trước");return;}if(rikka.shizuku.Shizuku.checkSelfPermission()!=0)rikka.shizuku.Shizuku.requestPermission(31);else toast("Shizuku đã cấp quyền");}catch(Exception e){toast(e.toString());}});
  button(root,"Shizuku: cấp quyền ADB cho ứng dụng",()->shell(new String[]{"pm","grant",getPackageName(),PERM}));
  button(root,"RRO: kiểm tra overlay Settings",()->shell(new String[]{"cmd","overlay","list","--user","current","com.android.settings"}));
  button(root,"RRO: kiểm tra khả năng tạo overlay",()->shell(new String[]{"cmd","overlay","help"}));
  button(root,"RRO: thông tin chính sách Settings",()->shell(new String[]{"cmd","overlay","dump","--user","current","com.android.settings"}));
  button(root,"RRO: thử nghiệm một chuỗi tiếng Việt",()->probeDialog());
  button(root,"RRO: bật riêng overlay thử nghiệm",()->shell(new String[]{"cmd","overlay","enable","--user","current","com.android.shell:VietNhatLanguageProbe"}));
  button(root,"RRO: hoàn tác thử nghiệm",()->shell(new String[]{"cmd","overlay","disable","--user","current","com.android.shell:VietNhatLanguageProbe"}));
  button(root,"RRO: kiểm tra giá trị tài nguyên",()->lookupDialog());
  button(root,"Settings: đường dẫn APK",()->shell(new String[]{"pm","path","com.android.settings"}));
  button(root,"Kiểm tra tài nguyên Settings",()->{try{android.content.res.Resources r=getPackageManager().getResourcesForApplication("com.android.settings"); boolean vi=false; for(String l:r.getAssets().getLocales())if(l.equals("vi")||l.startsWith("vi-")||l.startsWith("vi_"))vi=true;new AlertDialog.Builder(this).setMessage("Tài nguyên locale vi: "+(vi?"Có dấu hiệu hỗ trợ":"Không tìm thấy")+". Không chứng minh mọi chuỗi Settings đã được dịch; overlay RRO cần quyền và chính sách ROM phù hợp.").setPositiveButton("OK",null).show();}catch(Exception e){toast("Không đọc được tài nguyên Settings");}});
  button(root,"Hướng dẫn cấp quyền ADB",()->new AlertDialog.Builder(this).setTitle("Cấp quyền bằng máy tính").setMessage("Bật tùy chọn nhà phát triển và USB debugging. Kết nối máy tính, chấp nhận RSA rồi chạy:\n\n"+CMD).setPositiveButton("Sao chép lệnh",(d,w)->{((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("ADB",CMD));}).setNegativeButton("Đóng",null).show());
  button(root,"Áp dụng ngôn ngữ đã chọn",()->{if(selected==null){toast("Hãy chọn ngôn ngữ");return;}String tags=selected.toLanguageTag();new AlertDialog.Builder(this).setTitle("Áp dụng "+selected.getDisplayName(selected)).setMessage("Chỉ sử dụng bản dịch có sẵn trong ROM. Ngôn ngữ gốc được lưu trước khi thay đổi.").setPositiveButton("Áp dụng",(d,w)->apply(tags,true)).setNegativeButton("Hủy",null).show();});
  button(root,"Khôi phục ngôn ngữ ban đầu",()->{String old=getPreferences(0).getString("original","");if(old.isEmpty())toast("Chưa có bản sao lưu");else apply(old,false);});
  search=new EditText(this);search.setSingleLine(true);search.setHint("Tìm ngôn ngữ / mã locale");root.addView(search);
  ScrollView scroll=new ScrollView(this);list=new LinearLayout(this);list.setOrientation(1);scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,dp(420))); ScrollView outer=new ScrollView(this); setContentView(outer); outer.addView(root);
  TreeMap<String,Locale> unique=new TreeMap<>();for(Locale l:Locale.getAvailableLocales()){if(!l.getLanguage().isEmpty()&&!l.getLanguage().equals("und"))unique.put(l.toLanguageTag(),l);}for(String tag:new String[]{"vi-VN","en-US","zh-CN","zh-TW","ja-JP","ko-KR","th-TH"})unique.put(tag,Locale.forLanguageTag(tag));locales.addAll(unique.values());locales.sort(Comparator.comparing(l->l.getDisplayName(l),String.CASE_INSENSITIVE_ORDER));
  search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int c){render();}public void afterTextChanged(Editable e){}});render();refresh();
 }
 @Override protected void onResume(){super.onResume();if(status!=null)refresh();}
 private void refresh(){status.setText("Quyền ADB: "+(checkSelfPermission(PERM)==PackageManager.PERMISSION_GRANTED?"Đã cấp":"Chưa cấp")+"\nHiện tại: "+current()+"\nĐã chọn: "+(selected==null?"Chưa chọn":selected.toLanguageTag()));}
 private void render(){list.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.ROOT);for(Locale l:locales){String name=l.getDisplayName(l)+" — "+l.getDisplayName(Locale.forLanguageTag("vi"))+" ["+l.toLanguageTag()+"]";if(!name.toLowerCase(Locale.ROOT).contains(q))continue;TextView t=label(name,16);t.setMinHeight(dp(48));t.setGravity(Gravity.CENTER_VERTICAL);t.setOnClickListener(v->{selected=l;refresh();toast("Đã chọn "+l.toLanguageTag());});list.addView(t);View line=new View(this);line.setBackgroundColor(0xffdddddd);list.addView(line,new LinearLayout.LayoutParams(-1,1));}}
 private void lookupDialog(){EditText input=new EditText(this);input.setHint("settings_label");input.setText("settings_label");new AlertDialog.Builder(this).setTitle("Đọc chuỗi Settings").setView(input).setPositiveButton("Kiểm tra",(d,w)->{String key=input.getText().toString().trim();if(validKey(key))shell(new String[]{"cmd","overlay","lookup","--user","current","com.android.settings","com.android.settings:string/"+key});}).setNegativeButton("Hủy",null).show();}
 private boolean validKey(String key){if(key.matches("[a-zA-Z][a-zA-Z0-9_]{0,100}"))return true;toast("Tên tài nguyên không hợp lệ");return false;}
 private void probeDialog(){LinearLayout fields=new LinearLayout(this);fields.setOrientation(1);EditText key=new EditText(this);key.setText("settings_label");EditText group=new EditText(this);group.setHint("Tên nhóm overlayable (nếu có)");EditText value=new EditText(this);value.setText("Cài đặt");fields.addView(key);fields.addView(group);fields.addView(value);new AlertDialog.Builder(this).setTitle("Tạo overlay thử nghiệm").setMessage("Chỉ tạo overlay riêng, không thay đổi overlay Xiaomi. Kiểm tra cmd overlay help trước. Nếu bị từ chối, dừng thử nghiệm. Sau khi tạo, kiểm tra danh sách rồi bật riêng overlay thử nghiệm.").setView(fields).setPositiveButton("Tạo",(d,w)->{String k=key.getText().toString().trim(),g=group.getText().toString().trim(),v=value.getText().toString();if(!validKey(k)||(!g.isEmpty()&&!validKey(g))||v.isEmpty()||v.length()>200)return;ArrayList<String> args=new ArrayList<>(Arrays.asList("cmd","overlay","fabricate","--target","com.android.settings","--name","VietNhatLanguageProbe"));if(!g.isEmpty()){args.add("--target-name");args.add(g);}args.addAll(Arrays.asList("com.android.settings:string/"+k,"0x03",v));shell(args.toArray(new String[0]));}).setNegativeButton("Hủy",null).show();}
 private void shell(String[] args){try{if(!rikka.shizuku.Shizuku.pingBinder()||rikka.shizuku.Shizuku.checkSelfPermission()!=0){toast("Cần khởi động và cấp quyền Shizuku");return;}}catch(Exception e){toast(e.toString());return;}new Thread(()->{String result;try{java.lang.reflect.Method method=rikka.shizuku.Shizuku.class.getDeclaredMethod("newProcess",String[].class,String[].class,String.class);method.setAccessible(true);Process proc=(Process)method.invoke(null,args,null,null);java.io.ByteArrayOutputStream err=new java.io.ByteArrayOutputStream();Thread reader=new Thread(()->{try{proc.getErrorStream().transferTo(err);}catch(Exception ignored){}});reader.start();java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();proc.getInputStream().transferTo(out);int code=proc.waitFor();reader.join();result="Exit: "+code+"\n"+out.toString()+"\n"+err.toString();}catch(Exception e){result="Không thực thi được: "+e;}final String msg=result;runOnUiThread(()->{refresh();new AlertDialog.Builder(this).setTitle("Kết quả Shizuku").setMessage(msg).setNeutralButton("Sao chép",(d,w)->((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("RRO diagnostic",msg))).setPositiveButton("OK",null).show();});}).start();}
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 private void apply(String tags,boolean backup){if(checkSelfPermission(PERM)!=PackageManager.PERMISSION_GRANTED){toast("Chưa cấp quyền CHANGE_CONFIGURATION");return;}
  if(backup&&!getPreferences(0).contains("original")&&!getPreferences(0).edit().putString("original",current()).commit()){toast("Không lưu được bản sao lưu");return;}
  try{Class<?> picker=Class.forName("com.android.internal.app.LocalePicker");Method method=picker.getMethod("updateLocales",LocaleList.class);method.invoke(null,LocaleList.forLanguageTags(tags));new Handler(Looper.getMainLooper()).postDelayed(()->{refresh();if(current().equalsIgnoreCase(tags))toast("Đã xác nhận ngôn ngữ hệ thống");else toast("Chưa xác nhận thay đổi. ROM có thể chặn yêu cầu.");},1500);}
  catch(Exception e){new AlertDialog.Builder(this).setTitle("ROM không cho phép thao tác").setMessage("Không thể gọi API hệ thống: "+e.getClass().getSimpleName()+". Quyền ADB không bảo đảm API ẩn hoạt động. Có thể đổi ngôn ngữ trong Cài đặt nếu ROM hỗ trợ.").setPositiveButton("Mở cài đặt",(d,w)->startActivity(new Intent(android.provider.Settings.ACTION_LOCALE_SETTINGS))).setNegativeButton("Đóng",null).show();}
 }
}
import java.lang.Process;
