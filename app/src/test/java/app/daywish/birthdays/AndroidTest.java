package app.daywish.birthdays;
import android.app.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;
import java.time.*;
import java.util.*;
import app.daywish.birthdays.Book.Friend;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,manifest=Config.NONE)
public class AndroidTest {
 Context c;
 Friend friend(String name, LocalDate d){return new Friend(UUID.randomUUID().toString(),name,d.getMonthValue(),d.getDayOfMonth());}
 @Before public void init(){c=RuntimeEnvironment.getApplication();Book.prefs(c).edit().clear().commit();Reminders.channel(c);}
 @Test public void backup()throws Exception{
   Friend a=friend("Ananya ✨",LocalDate.of(2000,2,29));
   ArrayList<Friend> l=new ArrayList<>();l.add(a);assertTrue(Book.save(c,l));
   Friend b=Book.parse(Book.json(Book.read(c))).get(0);assertEquals(a.name,b.name);assertEquals(a.id,b.id);assertEquals(a.date,b.date);
   l.add(a);assertThrows(IllegalArgumentException.class,()->Book.parse(Book.json(l)));
   assertThrows(DateTimeException.class,()->new Friend(a.id,a.name,2,30));
   assertThrows(IllegalArgumentException.class,()->new Friend(a.id,"  ",2,28));
 }
 int alarms(){return shadowOf(Reminders.am(c)).getScheduledAlarms().size();}
 @Test public void alarmLifecycle(){
   org.robolectric.shadows.ShadowAlarmManager.setCanScheduleExactAlarms(false);
   LocalDate d=LocalDate.now().plusDays(4);ArrayList<Friend> l=new ArrayList<>();l.add(friend("A",d));Book.save(c,l);
   assertEquals(3,alarms());Reminders.sync(c);assertEquals(3,alarms());
   org.robolectric.shadows.ShadowAlarmManager.setCanScheduleExactAlarms(true);
   new Reminders().onReceive(c,new Intent(Intent.ACTION_BOOT_COMPLETED));assertEquals(6,alarms());
   l.clear();l.add(friend("B",d.plusDays(1)));Book.save(c,l);
   new Reminders().onReceive(c,new Intent(Intent.ACTION_TIMEZONE_CHANGED));assertEquals(6,alarms());
   for(int i=0;i<3;i++)assertEquals(d.plusDays(1).toString(),Book.prefs(c).getString("pending"+i,""));
   l.clear();Book.save(c,l);assertEquals(0,alarms());
 }
 @Test public void delivery(){
   LocalDate d=Instant.ofEpochMilli(System.currentTimeMillis()).atZone(ZoneId.systemDefault()).toLocalDate();
   ArrayList<Friend> l=new ArrayList<>();l.add(friend("Ananya",d));l.add(friend("Mira",d));
   Book.prefs(c).edit().putString("friends",Book.json(l)).commit();
   for(int i=0;i<3;i++)Book.prefs(c).edit().putInt("time"+i,1439).commit();
   Reminders r=new Reminders();Intent fire=new Intent(Reminders.FIRE);
   for(int i=0;i<3;i++){
     Book.prefs(c).edit().putInt("time"+i,0).putString("pending"+i,d.toString()).commit();r.onReceive(c,fire);
     Notification n=shadowOf(Reminders.nm(c)).getNotification(100+i);assertNotNull(n);
     assertEquals(Book.SLOTS[i],n.extras.getCharSequence(Notification.EXTRA_SUB_TEXT).toString());
     assertTrue(n.extras.getCharSequence(Notification.EXTRA_TEXT).toString().contains("Ananya, Mira"));
     assertEquals(d.toString(),Book.prefs(c).getString("sent"+i,""));
     Reminders.nm(c).cancelAll();r.onReceive(c,fire);assertEquals(0,shadowOf(Reminders.nm(c)).size());
   }
   Reminders.test(c);r.onReceive(c,new Intent(Reminders.TEST));assertNotNull(shadowOf(Reminders.nm(c)).getNotification(199));
 }
 void save(Home h){((Button)h.root.getChildAt(h.root.getChildCount()-2)).performClick();}
 @Test public void editor(){
   Home h=Robolectric.buildActivity(Home.class).setup().get();h.edit(null);save(h);assertEquals(2,h.page);
   h.field.setText("Ananya");save(h);assertEquals(0,h.page);assertEquals("Ananya",Book.read(h).get(0).name);
   h.edit(Book.read(h).get(0));h.field.setText("Mira");h.months.setSelection(0);h.days.setSelection(1);save(h);
   assertEquals(1,Book.read(h).size());assertEquals("Mira",Book.read(h).get(0).name);assertEquals(MonthDay.of(1,2),Book.read(h).get(0).date);
   h.settings();assertEquals(1,h.page);h.back();assertEquals(0,h.page);
 }
}