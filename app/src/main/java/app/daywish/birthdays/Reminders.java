package app.daywish.birthdays;

import android.app.*;
import android.content.*;
import android.os.SystemClock;
import java.time.*;
import java.util.*;

public class Reminders extends BroadcastReceiver {
    static final String CHANNEL="birthdays", TEST="app.daywish.TEST", FIRE="app.daywish.FIRE";
    static NotificationManager nm(Context c){return c.getSystemService(NotificationManager.class);}
    static AlarmManager am(Context c){return c.getSystemService(AlarmManager.class);}
    static void channel(Context c){
        NotificationChannel n=new NotificationChannel(CHANNEL,"Birthday wishes",NotificationManager.IMPORTANCE_HIGH);
        n.setDescription("Morning, afternoon and evening birthday reminders");
        nm(c).createNotificationChannel(n);
    }
    static boolean enabled(Context c){
        NotificationChannel n=nm(c).getNotificationChannel(CHANNEL);
        return nm(c).areNotificationsEnabled() && n!=null && n.getImportance()!=0;
    }
    static boolean precise(Context c){return am(c).canScheduleExactAlarms();}
    static PendingIntent pi(Context c,int code){
        return PendingIntent.getBroadcast(c,code,new Intent(c,Reminders.class).setAction(code==99?TEST:FIRE),PendingIntent.FLAG_IMMUTABLE);
    }
    static void arm(Context c,int i,long when){
        // Independent inexact fallback survives removal of exact alarm access.
        boolean exact=precise(c);
        if(exact)try {am(c).setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi(c,i));}
        catch(SecurityException denied){exact=false;}
        am(c).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when+(exact?60000:0),pi(c,10+i));
    }
    static void test(Context c){
        long t=SystemClock.elapsedRealtime()+15000;
        if(precise(c))try{am(c).setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,t,pi(c,99));return;}catch(SecurityException ignored){}
        am(c).setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,t,pi(c,99));
    }
    static synchronized void sync(Context c){
        channel(c);
        SharedPreferences p=Book.prefs(c);
        ArrayList<Book.Friend> list=Book.read(c);
        ZoneId zone=ZoneId.systemDefault();
        long now=System.currentTimeMillis();
        LocalDate today=Instant.ofEpochMilli(now).atZone(zone).toLocalDate();
        ArrayList<MonthDay> dates=new ArrayList<>();
        ArrayList<String> names=new ArrayList<>();
        for(Book.Friend f:list){
            dates.add(f.date);
            if(f.date.atYear(today.getYear()).equals(today))names.add(f.name);
        }
        SharedPreferences.Editor e=p.edit();
        for(int i=0;i<3;i++){
            int m=Book.minute(c,i);
            String pending=p.getString("pending"+i,""),sent=p.getString("sent"+i,"");
            LocalDate d=CalendarPlan.plan(dates,m,now,zone,pending,sent);
            if(d!=null && CalendarPlan.at(d,m,zone)<=now){
                if(!names.isEmpty()&&enabled(c)){
                    String title=names.size()==1?"It’s "+names.get(0)+"’s birthday":names.size()+" birthdays today";
                    String msg=names.size()==1?new String[]{"Start their day with a birthday wish.","A little birthday note could make their afternoon.","There’s still time to send a wish tonight."}[i]:
                        "Send a wish to "+String.join(", ",names.subList(0,Math.min(12,names.size())))+(names.size()>12?" and "+(names.size()-12)+" more.":".");
                    long expiry=today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()-now;
                    post(c,i,title,msg,Book.SLOTS[i],expiry);
                    e.putString("sent"+i,today.toString());
                }
                d=CalendarPlan.plan(dates,m,now,zone,"",today.toString());
            }
            if(d==null){
                e.remove("pending"+i);
                am(c).cancel(pi(c,i));am(c).cancel(pi(c,i+10));
            }else{
                e.putString("pending"+i,d.toString());
                arm(c,i,CalendarPlan.at(d,m,zone));
            }
        }
        e.commit();
    }
    static void post(Context c,int id,String title,String msg,String slot,long timeout){
        if(!enabled(c))return;
        PendingIntent open=PendingIntent.getActivity(c,80,new Intent(c,Home.class).setAction("app.daywish.OPEN").addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(c,CHANNEL).setSmallIcon(R.drawable.cake)
            .setColor(0xff702c46).setSubText(slot).setContentTitle(title).setContentText(msg)
            .setStyle(new Notification.BigTextStyle().bigText(msg)).setContentIntent(open)
            .setCategory(Notification.CATEGORY_REMINDER).setVisibility(Notification.VISIBILITY_PRIVATE)
            .setTimeoutAfter(timeout).setAutoCancel(true).build();
        try{nm(c).notify(100+id,n);}catch(SecurityException ignored){}
    }
    public void onReceive(Context c,Intent i){
        if(TEST.equals(i.getAction())){channel(c);post(c,99,"Your test reminder arrived","This is how a birthday reminder will appear.","Test",3600000);}
        else sync(c);
    }
}