package app.daywish.birthdays;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.provider.Settings;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.time.*;
import java.time.format.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import app.daywish.birthdays.Book.Friend;

public class Home extends Activity {
    final int paper=0xfffcf7ef, ink=0xff392330, muted=0xff715961, berry=0xff702c46, peach=0xffffdac9, blush=0xfff1e4e4, white=0xffffffff;
    int page=0,month,day; String id="",name="",query="";
    LinearLayout root,body,rows; EditText field; Spinner months,days;
    ArrayList<Friend> list; LocalDate today;
    final String perm="android.permission.POST_NOTIFICATIONS";
    int dp(float n){return Math.round(getResources().getDisplayMetrics().density*n);}
    void pad(View v,int h,int y){v.setPadding(dp(h),dp(y),dp(h),dp(y));}
    GradientDrawable bg(int color,int radius){GradientDrawable b=new GradientDrawable();b.setColor(color);b.setCornerRadius(dp(radius));return b;}
    void tap(View v,int color,int radius,Runnable click){
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x22663246),bg(color,radius),null));
        v.setOnClickListener(w->click.run());v.setFocusable(true);
    }
    LinearLayout col(LinearLayout p){LinearLayout v=new LinearLayout(this);v.setOrientation(1);if(p!=null)p.addView(v,-1,-2);return v;}
    LinearLayout row(LinearLayout p){LinearLayout v=new LinearLayout(this);v.setGravity(Gravity.CENTER_VERTICAL);p.addView(v,-1,-2);return v;}
    void grow(LinearLayout p,View child){p.addView(child,new LinearLayout.LayoutParams(0,-2,1));}
    void gap(LinearLayout p,int size){p.addView(new Space(this),dp(size),dp(size));}
    TextView txt(LinearLayout p,String value,int size,int color,String font){
        TextView t=new TextView(this);t.setText(value);t.setTextColor(color);t.setTextSize(size);
        t.setTypeface(Typeface.create(font,0));t.setIncludeFontPadding(false);
        if(p!=null)p.addView(t,-2,-2);return t;
    }
    void label(LinearLayout p,String s){txt(p,s,11,berry,"sans-serif-medium").setLetterSpacing(.14f);}
    void note(LinearLayout p,String s){txt(p,s,15,muted,"sans-serif").setLineSpacing(dp(2),1);}
    TextView title(LinearLayout p,String s,int size){return txt(p,s,size,ink,"serif");}
    Button button(LinearLayout p,String s,boolean main,Runnable click){
        Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setStateListAnimator(null);b.setTextColor(main?white:berry);b.setTextSize(15);b.setMinHeight(dp(50));
        tap(b,main?berry:blush,28,click);pad(b,16,8);p.addView(b,p.getOrientation()==1?-1:-2,-2);return b;
    }
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    void base(int n){
        page=n;today=LocalDate.now();root=col(null);root.setBackgroundColor(paper);root.setFocusableInTouchMode(true);setContentView(root);
        root.setOnApplyWindowInsetsListener((v,w)->{Insets i=w.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
            v.setPadding(i.left+dp(20),i.top,i.right+dp(20),i.bottom);return w;});root.requestApplyInsets();
        LinearLayout top=row(root);pad(top,0,12);
        if(n==0){
            ImageView logo=new ImageView(this);logo.setBackground(bg(berry,12));logo.setImageResource(R.drawable.cake);pad(logo,8,8);top.addView(logo,dp(36),dp(36));gap(top,9);
            grow(top,title(null,"Daywish",25));button(top,"Reminders",false,this::settings);
        }else button(top,"‹  Back",false,this::back);
        ScrollView sc=new ScrollView(this);sc.setVerticalScrollBarEnabled(false);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));body=col(null);sc.addView(body);gap(body,12);
    }
    void foot(String s,Runnable r){gap(root,10);button(root,s,true,r);gap(root,12);}
    void draw(){if(page==2)editor();else if(page==1)settings();else home();}
    public void onCreate(Bundle b){
        super.onCreate(b);getWindow().setDecorFitsSystemWindows(false);
        getWindow().getDecorView().getWindowInsetsController().setSystemBarsAppearance(24,24);
        if(b!=null){page=b.getInt("page");id=b.getString("id","");name=b.getString("name","");month=b.getInt("m");day=b.getInt("d");query=b.getString("query","");}
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,this::back);
        Reminders.channel(this);draw();
    }
    public void onResume(){super.onResume();Reminders.sync(this);if(page!=2)draw();}
    protected void onNewIntent(Intent intent){super.onNewIntent(intent);if(page!=2){query="";home();}}
    protected void onSaveInstanceState(Bundle b){
        super.onSaveInstanceState(b);b.putInt("page",page);b.putString("query",query);
        if(page==2){b.putString("id",id);b.putString("name",field.getText().toString());b.putInt("m",months.getSelectedItemPosition()+1);b.putInt("d",days.getSelectedItemPosition()+1);}
    }
    void back(){
        if(page==0){if(!query.isEmpty()){query="";home();}else finish();return;}
        if(page==2){
            Friend old=null;for(Friend f:Book.read(this))if(f.id.equals(id))old=f;
            if(!field.getText().toString().equals(old==null?"":old.name) || old!=null&&(months.getSelectedItemPosition()+1!=old.date.getMonthValue()||days.getSelectedItemPosition()+1!=old.date.getDayOfMonth())){
                new AlertDialog.Builder(this).setTitle("Discard changes?").setNegativeButton("Keep editing",null).setPositiveButton("Discard",(d,w)->home()).show();return;
            }
        }home();
    }
    String fmt(LocalDate d,String pattern){return d.format(DateTimeFormatter.ofPattern(pattern,Locale.getDefault()));}
    LocalDate next(Friend f){return CalendarPlan.next(f.date,today);}
    String until(Friend f){long n=ChronoUnit.DAYS.between(today,next(f));return n==0?"Today":n==1?"Tomorrow":"In "+n+" days";}
    String time(int i){
        int m=Book.minute(this,i);return LocalTime.of(m/60,m%60).format(DateTimeFormatter.ofPattern(android.text.format.DateFormat.is24HourFormat(this)?"HH:mm":"h:mm a",Locale.getDefault()));
    }
    void home(){
        base(0);list=Book.read(this);list.sort(Comparator.comparing((Friend f)->next(f)).thenComparing(f->f.name,String.CASE_INSENSITIVE_ORDER));
        label(body,fmt(today,"EEEE  /  d MMMM").toUpperCase(Locale.getDefault()));gap(body,7);title(body,"Birthday book",36);gap(body,19);
        LinearLayout hero=row(body);hero.setMinimumHeight(dp(155));hero.setBackground(bg(peach,22));pad(hero,18,20);
        LinearLayout h=col(null);grow(hero,h);
        Friend f=list.isEmpty()?null:list.get(0);
        int count=0;if(f!=null)for(Friend friend:list)if(next(friend).equals(next(f)))count++;
        label(h,f==null?"FIRST WISH":next(f).equals(today)?"CELEBRATE TODAY":"UP NEXT");gap(h,9);
        TextView header=title(h,f==null?"Make a wish.":count>1?count+" birthdays":f.name,28);header.setMaxLines(2);header.setEllipsize(TextUtils.TruncateAt.END);gap(h,8);
        note(h,f==null?"A little space for the people you celebrate.":fmt(next(f),"d MMM")+"  ·  "+until(f));
        hero.addView(new Cake(this),dp(94),dp(105));
        gap(body,14);
        boolean ok=Reminders.enabled(this),exact=Reminders.precise(this);
        LinearLayout strip=row(body);tap(strip,0xffefe9de,15,this::settings);pad(strip,15,14);
        LinearLayout s=col(null);grow(strip,s);
        txt(s,!ok?"Turn on birthday alerts":exact?"Three wishes a day":"Flexible reminder timing",15,ink,"sans-serif-medium");gap(s,4);
        note(s,!ok?"Set up your three reminders":time(0)+"  ·  "+time(1)+"  ·  "+time(2));txt(strip,"›",24,berry,"serif");
        gap(body,27);label(body,"SAVED BIRTHDAYS   /   "+list.size());gap(body,12);
        if(list.size()>=5){
            EditText search=input(body,"Find a friend");search.setText(query);
            search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int d){}public void afterTextChanged(Editable e){query=e.toString();fill(40);}public void onTextChanged(CharSequence s,int a,int b,int c){}});
            gap(body,12);
        }else query="";
        rows=col(body);fill(40);foot("＋  Add birthday",()->edit(null));
    }
    void fill(int limit){
        rows.removeAllViews();int n=0;
        for(Friend f:list){
            if(!f.name.toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT)))continue;
            if(n++>=limit){button(rows,"Show more",false,()->fill(limit+40));break;}
            LinearLayout r=row(rows);tap(r,white,16,()->edit(f));pad(r,12,12);
            LinearLayout tile=col(null);tile.setGravity(Gravity.CENTER);tile.setBackground(bg(new int[]{0xfff8e1de,0xffe9e2f4,0xffdfebde,0xfff9ebca}[Math.floorMod(f.id.hashCode(),4)],13));tile.setMinimumHeight(dp(54));r.addView(tile,dp(58),-2);
            txt(tile,fmt(f.date.atYear(2000),"MMM").toUpperCase(Locale.getDefault()),11,ink,"sans-serif-medium");title(tile,""+f.date.getDayOfMonth(),22);
            gap(r,14);LinearLayout c=col(null);grow(r,c);txt(c,f.name,18,ink,"sans-serif-medium");gap(c,4);note(c,until(f)+"  ·  "+fmt(next(f),"EEE, d MMM"));gap(r,6);txt(r,"›",23,muted,"serif");gap(rows,8);
        }
        if(n==0){LinearLayout c=col(rows);c.setBackground(bg(white,17));pad(c,18,20);title(c,list.isEmpty()?"Who’s first?":"No matches",22);gap(c,7);note(c,list.isEmpty()?"Add a name and a date. Daywish will remember it every year.":"Try a different name.");}
    }
    EditText input(LinearLayout p,String hint){
        EditText t=new EditText(this);t.setSingleLine();t.setTextSize(18);t.setHint(hint);t.setBackground(bg(white,14));pad(t,15,13);p.addView(t,-1,-2);return t;
    }
    void edit(Friend f){id=f==null?"":f.id;name=f==null?"":f.name;MonthDay date=f==null?MonthDay.now():f.date;month=date.getMonthValue();day=date.getDayOfMonth();editor();}
    void choices(Spinner v,String[] a,int selected){ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,a);v.setAdapter(ad);v.setSelection(Math.min(a.length,selected)-1);}
    void setDays(int m,int d){String[] a=new String[Month.of(m).maxLength()];for(int i=1;i<=a.length;i++)a[i-1]=""+i;choices(days,a,d);}
    Spinner spinner(LinearLayout p,String s,float weight){
        LinearLayout v=col(null);p.addView(v,new LinearLayout.LayoutParams(0,-2,weight));label(v,s);gap(v,9);LinearLayout box=col(v);box.setBackground(bg(white,14));Spinner sp=new Spinner(this,Spinner.MODE_DIALOG);sp.setPrompt("Choose "+s.toLowerCase(Locale.ROOT));sp.setMinimumHeight(dp(54));box.addView(sp,-1,-2);return sp;
    }
    void editor(){
        base(2);label(body,"BIRTHDAY BOOK");gap(body,8);title(body,id.isEmpty()?"Add birthday":"Edit birthday",32);gap(body,25);
        label(body,"FRIEND’S NAME");gap(body,9);field=input(body,"Name or nickname");field.setInputType(0x2001);field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});field.setText(name);
        gap(body,22);LinearLayout dates=row(body);months=spinner(dates,"MONTH",2);gap(dates,12);days=spinner(dates,"DAY",1);
        String[] a=new String[12];for(int i=1;i<=12;i++)a[i-1]=Month.of(i).getDisplayName(TextStyle.FULL,Locale.getDefault());choices(months,a,month);setDays(month,day);
        months.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int pos,long l){if(month!=pos+1){month=pos+1;setDays(month,days.getSelectedItemPosition()+1);}}});
        gap(body,16);note(body,"Repeats every year. February 29 is celebrated on February 28 in non-leap years.");
        if(!id.isEmpty()){gap(body,26);button(body,"Delete birthday",false,()->new AlertDialog.Builder(this).setTitle("Delete birthday?").setMessage("This entry and its future reminders will be removed.").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{ArrayList<Friend> l=Book.read(this);l.removeIf(x->x.id.equals(id));if(save(l))home();}).show());}
        foot("Save birthday",()->{
            ArrayList<Friend> l=Book.read(this);boolean first=l.isEmpty();Friend f;
            try{f=new Friend(id.isEmpty()?UUID.randomUUID().toString():id,field.getText().toString(),months.getSelectedItemPosition()+1,days.getSelectedItemPosition()+1);}catch(Exception e){field.setError("Check the name and date");return;}
            l.removeIf(x->x.id.equals(id));l.add(f);
            if(save(l)){query="";home();if(first&&!Reminders.enabled(this))notifyAccess();}
        });
    }
    boolean save(ArrayList<Friend> l){if(Book.save(this,l))return true;toast("Couldn’t save. Check free space and the 2,000 birthday limit.");return false;}
    void system(Intent i){try{startActivity(i);}catch(Exception e){toast("Open Daywish in Android Settings to change access.");}}
    void notifyAccess(){
        if(checkSelfPermission(perm)!=PackageManager.PERMISSION_GRANTED && (!Book.prefs(this).getBoolean("asked",false)||shouldShowRequestPermissionRationale(perm))){
            Book.prefs(this).edit().putBoolean("asked",true).apply();requestPermissions(new String[]{perm},10);
        }else system(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()));
    }
    public void onRequestPermissionsResult(int req,String[] permissions,int[] grants){super.onRequestPermissionsResult(req,permissions,grants);if(page!=2)draw();}
    void settings(){
        base(1);label(body,"DAYWISH  /  PREFERENCES");gap(body,8);title(body,"Reminders",34);gap(body,10);
        note(body,"Three reminders on each birthday, in your local time. Friends with the same date share each alert.");
        gap(body,22);label(body,"YOUR SCHEDULE");gap(body,10);
        for(int j=0;j<3;j++){final int i=j;LinearLayout r=row(body);tap(r,white,14,()->pick(i));pad(r,16,16);grow(r,txt(null,Book.SLOTS[i],17,ink,"sans-serif-medium"));txt(r,time(i)+"  ›",17,berry,"sans-serif-medium");gap(body,6);}
        gap(body,18);label(body,"DELIVERY");gap(body,10);
        boolean enabled=Reminders.enabled(this),precise=Reminders.precise(this);
        button(body,enabled?"Notifications on  ·  Manage":"Allow notifications",!enabled,this::notifyAccess);gap(body,8);
        if(!precise){button(body,"Enable precise timing",false,()->system(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName()))));gap(body,8);}
        note(body,precise?"Precise timing is on. Your phone’s sound and Do Not Disturb settings still apply.":"Android may delay alerts. Allow Alarms & reminders for precise timing.");
        gap(body,12);button(body,"Schedule test reminder",false,()->{
            if(!Reminders.enabled(this)){toast("Allow notifications, then try the test again.");notifyAccess();return;}
            Reminders.test(this);toast(Reminders.precise(this)?"Test scheduled in 15 seconds. You can leave the app.":"Test scheduled in 15 seconds. Android may delay it.");
        });
        gap(body,23);label(body,"LONG-TERM USE");gap(body,10);note(body,"If you rarely open Daywish, turn off “Manage app if unused” in App info to keep permissions active. Reopen Daywish after a force stop.");gap(body,10);
        button(body,"Open app info",false,()->system(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName()))));
        gap(body,23);label(body,"BIRTHDAY BACKUP");gap(body,10);note(body,"Your book stays on this phone until you export it. The file contains readable names and dates. Keep a copy somewhere private before uninstalling or switching phones.");
        gap(body,10);button(body,"Export birthdays",false,()->document(true));gap(body,8);button(body,"Import birthdays",false,()->document(false));gap(body,24);
    }
    void pick(int i){
        int m=Book.minute(this,i);
        new TimePickerDialog(this,(v,h,min)->{
            int n=h*60+min;
            if((i>0&&n<=Book.minute(this,i-1))||(i<2&&n>=Book.minute(this,i+1))){toast("Keep the three times in order from morning to evening.");return;}
            if(n!=m){
                Book.prefs(this).edit().putInt("time"+i,n).remove("pending"+i).commit();
                Reminders.sync(this);toast("Time saved. Slots already delivered today won’t repeat.");
            }settings();
        },m/60,m%60,android.text.format.DateFormat.is24HourFormat(this)).show();
    }
    void document(boolean export){
        Intent i=new Intent(export?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(export?"application/json":"*/*");
        if(export)i.putExtra(Intent.EXTRA_TITLE,"Daywish-"+LocalDate.now()+".json");
        try{startActivityForResult(i,export?41:42);}catch(Exception e){toast("No file picker available.");}
    }
    protected void onActivityResult(int request,int result,Intent file){
        super.onActivityResult(request,result,file);
        if(result!=RESULT_OK||file==null||file.getData()==null)return;
        Uri uri=file.getData();
        new Thread(()->{try{
            if(request==41){try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){out.write(Book.json(Book.read(this)).getBytes(StandardCharsets.UTF_8));}runOnUiThread(()->toast("Birthday book exported."));}
            if(request==42){
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                try(InputStream in=getContentResolver().openInputStream(uri)){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(bytes.size()+n>1500000)throw new IOException();bytes.write(buf,0,n);}}
                ArrayList<Friend> items=Book.parse(bytes.toString("UTF-8"));
                runOnUiThread(()->{if(isDestroyed()||isFinishing()){toast("Please import again.");return;}new AlertDialog.Builder(this).setTitle("Import birthdays?").setMessage("Found "+items.size()+" entries. New entries will be added. Existing entries with the same ID will stay unchanged.").setNegativeButton("Cancel",null).setPositiveButton("Import",(d,w)->{
                    ArrayList<Friend> l=Book.read(this);int before=l.size();Set<String> ids=new HashSet<>();for(Friend f:l)ids.add(f.id);for(Friend f:items)if(ids.add(f.id))l.add(f);
                    if(save(l)){query="";home();toast((l.size()-before)+" birthdays added.");}
                }).show();});
            }
        }catch(Exception | StackOverflowError e){runOnUiThread(()->toast(request==42?"Couldn’t read this Daywish backup. Nothing was imported.":"Couldn’t export the file."));}}).start();
    }
}

