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
    int page=0,month,day; String id="",name="",query="";
    LinearLayout root,body,rows; EditText field; Spinner months,days;
    ArrayList<Friend> list; LocalDate today;
    final String perm="android.permission.POST_NOTIFICATIONS";
    int dp(float n){return Math.round(getResources().getDisplayMetrics().density*n);}
    void pad(View v,int h,int y){v.setPadding(dp(h),dp(y),dp(h),dp(y));}
    GradientDrawable bg(int color,int radius){GradientDrawable b=new GradientDrawable();b.setColor(color);b.setCornerRadius(dp(radius));return b;}
    void tap(View v,int color,int radius,Runnable click){
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x337569cc),bg(color,radius),null));
        press(v);v.setOnClickListener(w->click.run());v.setFocusable(true);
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
    TextView title(LinearLayout p,String s,int size){return bold(p,s,size,ink);}
    Button button(LinearLayout p,String s,boolean main,Runnable click){
        Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setStateListAnimator(null);b.setTextColor(main?onPrimary:berry);b.setTextSize(16);b.setLetterSpacing(0);b.setMinHeight(dp(main?56:49));
        tap(b,main?primary:blush,28,click);pad(b,16,8);p.addView(b,p.getOrientation()==1?-1:-2,-2);return b;
    }
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    boolean dark,registered,wasOn,wasExact;
    int paper,ink,muted,berry,blush,white,primary,onPrimary;
    final int violet=0xff5041d7,lime=0xffdeff85,black=0xff252137;
    final int[] pastels={0xffdfd6ff,0xffffd7e7,0xffd6f4b3,0xffffe2ae,0xffc6ecfc};
    final int[] slots={0xffffdeb9,0xffdcf6ac,0xffe1d8ff};
    ScrollView sc;
    int scroll,limit=30;
    android.window.OnBackInvokedCallback callback;
    Runnable filter;
    void theme(){
        dark=(getResources().getConfiguration().uiMode&48)==32;
        paper=dark?0xff15141d:0xfff5f4fc;ink=dark?0xfff5f2ff:black;
        muted=dark?0xffc0bacc:0xff645f72;white=dark?0xff262431:0xffffffff;
        blush=dark?0xff353144:0xffeae7fa;berry=dark?0xffc4b9ff:violet;
        primary=dark?0xffc4b9ff:violet;onPrimary=dark?black:-1;
    }
    boolean motion(){return android.animation.ValueAnimator.areAnimatorsEnabled();}
    void enter(View v,int direction){
        if(!motion())return;
        v.setTranslationX(dp(19)*direction);v.setAlpha(.55f);
        v.animate().alpha(1).translationX(0).setDuration(235).setInterpolator(new android.view.animation.PathInterpolator(.18f,.78f,.19f,1)).start();
    }
    void press(View v){
        android.animation.StateListAnimator state=new android.animation.StateListAnimator();
        for(int j=0;j<2;j++){
            float scale=j==0?.975f:1;
            android.animation.ObjectAnimator a=android.animation.ObjectAnimator.ofPropertyValuesHolder(v,android.animation.PropertyValuesHolder.ofFloat(View.SCALE_X,scale),android.animation.PropertyValuesHolder.ofFloat(View.SCALE_Y,scale));
            a.setDuration(j==0?90:190);
            state.addState(j==0?new int[]{android.R.attr.state_pressed}:new int[0],a);
        }v.setStateListAnimator(state);
    }
    android.window.OnBackInvokedCallback gestures(){
        if(android.os.Build.VERSION.SDK_INT<34)return this::back;
        return new android.window.OnBackAnimationCallback(){
            public void onBackProgressed(android.window.BackEvent e){
                if(!motion())return;
                float k=e.getProgress();sc.animate().cancel();sc.setTranslationX(dp(44)*k*(e.getSwipeEdge()==0?1:-1));sc.setAlpha(1-.28f*k);
            }
            public void onBackCancelled(){sc.animate().translationX(0).alpha(1).setDuration(180).start();}
            public void onBackInvoked(){onBackCancelled();back();}
        };
    }
    void updateBack(){
        boolean need=page!=0||!query.isEmpty();if(need==registered)return;
        if(need)getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,callback);
        else getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(callback);
        registered=need;
    }
    Art icon(LinearLayout p,int kind,int tint,int size,int inset){
        Art a=new Art(this,kind,tint);pad(a,inset,inset);p.addView(a,dp(size),dp(size));return a;
    }
    Art control(LinearLayout p,int kind,String description,Runnable action){
        Art a=icon(p,kind,ink,48,13);tap(a,white,24,action);a.setContentDescription(description);return a;
    }
    TextView bold(LinearLayout p,String s,int size,int color){
        TextView v=txt(p,s,size,color,"sans-serif");v.setTypeface(Typeface.create(Typeface.DEFAULT,700,false));v.setLetterSpacing(-.04f);return v;
    }
    void tag(LinearLayout p,String s,int color){
        txt(p,s,10,color,"sans-serif-medium").setLetterSpacing(.14f);
    }
    void pill(LinearLayout p,String s,int bg,int fg){
        TextView v=txt(p,s,13,fg,"sans-serif-medium");v.setBackground(bg(bg,24));pad(v,12,6);
    }
    void base(int n){
        boolean transition=root!=null&&page!=n;
        if(root!=null && page==0){if(filter!=null)root.removeCallbacks(filter);if(transition)scroll=sc.getScrollY();}
        int oldY=root!=null&&page==n&&n==1?sc.getScrollY():0;
        page=n;today=LocalDate.now();wasOn=Reminders.enabled(this);wasExact=Reminders.precise(this);updateBack();
        root=col(null);root.setBackgroundColor(paper);pad(root,20,0);root.setFocusableInTouchMode(true);setContentView(root);
        root.setOnApplyWindowInsetsListener((v,w)->{Insets i=w.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
            v.setPadding(i.left+dp(20),i.top,i.right+dp(20),i.bottom);return w;});root.requestApplyInsets();
        LinearLayout top=row(root);pad(top,0,8);
        if(n==0){
            icon(top,Art.FLOWER,berry,29,0);gap(top,8);
            grow(top,bold(null,"daywish",26,ink));control(top,Art.BELL,"Reminder settings",this::settings);
        }else {control(top,Art.BACK,"Back",this::back);gap(top,14);txt(top,n==1?"Preferences":"Birthday book",16,muted,"sans-serif-medium");}
        sc=new ScrollView(this);sc.setVerticalScrollBarEnabled(false);sc.setEdgeEffectColor(berry);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));body=col(null);sc.addView(body);gap(body,10);
        if(transition)enter(sc,n==0?-1:1);
        ScrollView sv=sc;int y=n==0?scroll:oldY;if(y>0)sv.post(()->sv.scrollTo(0,y));
    }
    void foot(String s,Runnable r){gap(root,10);button(root,s,true,r);gap(root,12);}
    void draw(){if(page==2)editor();else if(page==1)settings();else home();}
    public void onCreate(Bundle b){
        super.onCreate(b);theme();getWindow().setDecorFitsSystemWindows(false);
        getWindow().getDecorView().getWindowInsetsController().setSystemBarsAppearance(dark?0:24,24);
        if(b!=null){page=b.getInt("page");id=b.getString("id","");name=b.getString("name","");month=b.getInt("m");day=b.getInt("d");query=b.getString("query","");}
        callback=gestures();
        Reminders.channel(this);draw();
    }
    public void onResume(){super.onResume();Reminders.sync(this);if(page!=2 && (wasOn!=Reminders.enabled(this)||wasExact!=Reminders.precise(this)||!today.equals(LocalDate.now())))draw();}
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
        tag(body,fmt(today,"EEEE, d MMMM").toUpperCase(Locale.getDefault()),muted);gap(body,4);title(body,"Birthday book",38);gap(body,16);
        FrameLayout hero=new FrameLayout(this);body.addView(hero,-1,-2);
        GradientDrawable gradient=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff4841c6,0xff6751ed});
        gradient.setCornerRadius(dp(26));hero.setBackground(gradient);hero.setClipToOutline(true);hero.setMinimumHeight(dp(166));
        int artWidth=Math.min(148,(getResources().getConfiguration().screenWidthDp-40)*39/100);
        Art art=new Art(this,Art.BALLOONS,-1);
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(dp(artWidth),dp(artWidth*1.10f),Gravity.BOTTOM|Gravity.RIGHT);lp.rightMargin=dp(7);hero.addView(art,lp);
        LinearLayout h=col(null);hero.addView(h,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER_VERTICAL));h.setPadding(dp(21),dp(17),dp(artWidth+9),dp(17));
        Friend f=list.isEmpty()?null:list.get(0);
        int count=0;if(f!=null)for(Friend friend:list)if(next(friend).equals(next(f)))count++;
        LinearLayout heading=row(h);View dot=new View(this);dot.setBackground(bg(lime,5));heading.addView(dot,dp(7),dp(7));gap(heading,8);
        tag(heading,f==null?"FIRST BIRTHDAY":"UP NEXT",-1);gap(h,10);
        TextView header=bold(h,f==null?"First wish":count>1?count+" birthdays":f.name,32,-1);header.setMaxLines(2);header.setEllipsize(TextUtils.TruncateAt.END);gap(h,3);
        txt(h,f==null?"Start with a friend.":fmt(next(f),"EEEE, d MMM"),15,-1,"sans-serif");gap(h,17);
        pill(h,f==null?"Every year":until(f),lime,black);
        gap(body,12);
        LinearLayout strip=col(body);tap(strip,white,20,this::settings);pad(strip,16,13);
        LinearLayout line=row(strip);grow(line,txt(null,"Birthday reminders",15,ink,"sans-serif-medium"));
        if(!wasOn)txt(line,"Set up",13,berry,"sans-serif-medium");
        else if(!wasExact)txt(line,"Flexible",12,muted,"sans-serif-medium");
        gap(line,6);icon(line,Art.NEXT,muted,15,0);
        gap(strip,12);schedule(strip);
        gap(body,23);LinearLayout section=row(body);title(section,"Your people",23);gap(section,9);pill(section,""+list.size(),blush,ink);
        gap(body,12);
        if(list.size()>=5){
            EditText search=input(body,"Find a friend");search.setText(query);
            search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int d){}public void afterTextChanged(Editable e){query=e.toString();updateBack();if(filter!=null)root.removeCallbacks(filter);filter=()->{if(page==0)fill(30);};root.postDelayed(filter,100);}public void onTextChanged(CharSequence s,int a,int b,int c){}});
            gap(body,12);
        }else {query="";updateBack();}
        rows=col(body);fill(limit);foot("＋  Add birthday",()->edit(null));
    }
    void schedule(LinearLayout parent){
        boolean stacked=getResources().getConfiguration().fontScale>1.25f||getResources().getConfiguration().screenWidthDp<352;
        LinearLayout line=stacked?col(parent):row(parent);
        for(int i=0;i<3;i++){
            LinearLayout cell=new LinearLayout(this);cell.setGravity(Gravity.CENTER_VERTICAL);
            if(stacked){line.addView(cell,-1,-2);pad(cell,0,3);}else grow(line,cell);
            icon(cell,i,black,27,6).setBackground(bg(slots[i],20));gap(cell,6);
            txt(cell,time(i),13,ink,"sans-serif-medium");cell.setContentDescription(Book.SLOTS[i]+" "+time(i));
        }
    }
    void fill(int max){
        limit=max;rows.removeAllViews();append(0,max);
    }
    void append(int start,int max){
        int n=0;String filter=query.trim().toLowerCase(Locale.ROOT);
        for(Friend f:list){
            if(!f.name.toLowerCase(Locale.ROOT).contains(filter))continue;
            if(n++<start)continue;
            if(n>max){button(rows,"Show more",false,()->{rows.removeViewAt(rows.getChildCount()-1);limit=max+30;append(max,limit);});break;}
            LinearLayout r=row(rows);tap(r,white,20,()->edit(f));pad(r,11,10);
            LinearLayout tile=col(null);tile.setGravity(Gravity.CENTER);tile.setBackground(bg(pastels[(n-1)%5],16));tile.setMinimumHeight(dp(52));r.addView(tile,dp(55),-2);
            txt(tile,fmt(f.date.atYear(2000),"MMM").toUpperCase(Locale.getDefault()),10,black,"sans-serif-medium").setLetterSpacing(.08f);bold(tile,""+f.date.getDayOfMonth(),22,black);
            gap(r,15);LinearLayout c=col(null);grow(r,c);bold(c,f.name,18,ink);gap(c,3);txt(c,until(f),14,muted,"sans-serif");gap(r,6);icon(r,Art.NEXT,muted,18,0);gap(r,5);gap(rows,7);
        }
        if(n==0){LinearLayout c=col(rows);c.setBackground(bg(white,20));pad(c,18,20);title(c,list.isEmpty()?"Who’s first?":"No matches",22);gap(c,7);note(c,list.isEmpty()?"Add a name and a date to start your book.":"Try a different name.");}
    }
    EditText input(LinearLayout p,String hint){
        EditText t=new EditText(this);t.setSingleLine();t.setTextSize(18);t.setHint(hint);t.setTextColor(ink);t.setHintTextColor(muted);t.setBackground(bg(white,14));pad(t,15,13);p.addView(t,-1,-2);return t;
    }
    void edit(Friend f){id=f==null?"":f.id;name=f==null?"":f.name;MonthDay date=f==null?MonthDay.now():f.date;month=date.getMonthValue();day=date.getDayOfMonth();editor();}
    void choices(Spinner v,String[] a,int selected){ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,a);v.setAdapter(ad);v.setSelection(Math.min(a.length,selected)-1);}
    void setDays(int m,int d){String[] a=new String[Month.of(m).maxLength()];for(int i=1;i<=a.length;i++)a[i-1]=""+i;choices(days,a,d);}
    Spinner spinner(LinearLayout p,String s,float weight){
        LinearLayout v=col(null);p.addView(v,new LinearLayout.LayoutParams(0,-2,weight));label(v,s);gap(v,9);LinearLayout box=col(v);box.setBackground(bg(white,14));Spinner sp=new Spinner(this,Spinner.MODE_DIALOG);sp.setPrompt("Choose "+s.toLowerCase(Locale.ROOT));sp.setMinimumHeight(dp(54));box.addView(sp,-1,-2);return sp;
    }
    TextView cardName,cardDate;
    void refreshCard(){
        if(page!=2||field==null||months==null||days==null)return;
        String s=field.getText().toString().trim();cardName.setText(s.isEmpty()?"Your friend":s);
        int m=months.getSelectedItemPosition()+1,d=days.getSelectedItemPosition()+1;
        if(m>0&&d>0)cardDate.setText(fmt(LocalDate.of(2000,m,Math.min(d,Month.of(m).maxLength())),"d MMMM"));
    }
    void editor(){
        base(2);title(body,id.isEmpty()?"Add birthday":"Edit birthday",36);gap(body,19);
        LinearLayout card=row(body);pad(card,20,18);card.setBackground(bg(0xffded7ff,24));LinearLayout detail=col(null);grow(card,detail);
        tag(detail,"BIRTHDAY CARD",black);gap(detail,10);cardName=bold(detail,"",26,black);cardName.setMaxLines(1);cardName.setEllipsize(TextUtils.TruncateAt.END);gap(detail,4);
        cardDate=txt(detail,"",16,black,"sans-serif");
        Art stamp=icon(card,Art.FLOWER,violet,62,0);stamp.setRotation(12);gap(body,26);
        label(body,"FRIEND’S NAME");gap(body,9);field=input(body,"Name or nickname");field.setInputType(0x2001);field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});field.setText(name);
        gap(body,22);LinearLayout dates=row(body);months=spinner(dates,"MONTH",2);gap(dates,12);days=spinner(dates,"DAY",1);
        String[] a=new String[12];for(int i=1;i<=12;i++)a[i-1]=Month.of(i).getDisplayName(TextStyle.FULL,Locale.getDefault());choices(months,a,month);setDays(month,day);
        months.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int pos,long l){if(month!=pos+1){month=pos+1;setDays(month,days.getSelectedItemPosition()+1);}refreshCard();}});
        days.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int pos,long l){refreshCard();}});
        field.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int d){}public void afterTextChanged(Editable e){refreshCard();}public void onTextChanged(CharSequence s,int a,int b,int c){}});
        refreshCard();gap(body,23);
        LinearLayout cadence=row(body);icon(cadence,Art.REPEAT,berry,20,0);gap(cadence,9);txt(cadence,"Repeats every year",16,ink,"sans-serif-medium");gap(body,8);
        note(body,"February 29 birthdays fall on February 28 in non-leap years.");
        if(!id.isEmpty()){gap(body,26);button(body,"Delete birthday",false,()->new AlertDialog.Builder(this).setTitle("Delete birthday?").setMessage("This entry and its future reminders will be removed.").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{ArrayList<Friend> l=Book.read(this);l.removeIf(x->x.id.equals(id));if(save(l))home();}).show());}
        foot("Save birthday",()->{
            ArrayList<Friend> l=Book.read(this);boolean first=l.isEmpty();Friend f;
            try{f=new Friend(id.isEmpty()?UUID.randomUUID().toString():id,field.getText().toString(),months.getSelectedItemPosition()+1,days.getSelectedItemPosition()+1);}catch(Exception e){field.setError("Check the name and date");return;}
            l.removeIf(x->x.id.equals(id));l.add(f);
            if(save(l)){query="";home();if(first&&!Reminders.enabled(this))notifyAccess();}
        });
    }
    boolean save(ArrayList<Friend> l){if(Book.save(this,l)){root.performHapticFeedback(HapticFeedbackConstants.CONFIRM);scroll=0;return true; }toast("Couldn’t save. Check free space and the 2,000 birthday limit.");return false;}
    void system(Intent i){try{startActivity(i);}catch(Exception e){toast("Open Daywish in Android Settings to change access.");}}
    void notifyAccess(){
        if(checkSelfPermission(perm)!=PackageManager.PERMISSION_GRANTED && (!Book.prefs(this).getBoolean("asked",false)||shouldShowRequestPermissionRationale(perm))){
            Book.prefs(this).edit().putBoolean("asked",true).apply();requestPermissions(new String[]{perm},10);
        }else system(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()));
    }
    public void onRequestPermissionsResult(int req,String[] permissions,int[] grants){super.onRequestPermissionsResult(req,permissions,grants);if(page!=2)draw();}
    void settings(){
        base(1);title(body,"Reminders",36);gap(body,8);
        note(body,"Three moments on each birthday, in your local time. Friends with the same date share each alert.");
        gap(body,25);label(body,"YOUR SCHEDULE");gap(body,12);
        for(int j=0;j<3;j++){
            final int i=j;LinearLayout r=row(body);tap(r,white,20,()->pick(i));pad(r,14,11);
            icon(r,i,black,42,10).setBackground(bg(slots[i],22));gap(r,12);
            grow(r,txt(null,Book.SLOTS[i],16,ink,"sans-serif-medium"));txt(r,time(i),16,berry,"sans-serif-medium");gap(r,8);icon(r,Art.NEXT,muted,15,0);gap(body,6);
        }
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

