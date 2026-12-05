package app.daywish.birthdays;
import java.time.*;
import java.util.*;

public class CalendarTest {
 static int checks=0;
 static void eq(Object a,Object b){checks++;if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
    ZoneId ny=ZoneId.of("America/New_York");
    LocalDate date=LocalDate.of(2027,12,31);String key=date.toString();LocalDate next=date.plusYears(1);
    MonthDay md=MonthDay.from(date);
    for(String z:Arrays.asList("Asia/Kolkata","UTC","Pacific/Auckland","America/New_York")){
        ZoneId zone=ZoneId.of(z);
        for(int minute:new int[]{0,540,780,1140,1439}){
            long due=CalendarPlan.at(date,minute,zone);
            List<MonthDay> dates=Arrays.asList(md,md);
            eq(CalendarPlan.plan(dates,minute,due-1,zone,"",""),date);
            eq(CalendarPlan.plan(dates,minute,due,zone,key,""),date);
            eq(CalendarPlan.plan(dates,minute,due+1,zone,"",""),next);
            eq(CalendarPlan.plan(dates,minute,due+1,zone,key,""),date);
            eq(CalendarPlan.plan(dates,minute,due,zone,key,key),next);
            eq(CalendarPlan.plan(dates,minute,CalendarPlan.at(date.plusDays(1),0,zone),zone,key,""),next);
            eq(CalendarPlan.plan(Collections.emptyList(),minute,due,zone,key,""),null);
            eq(CalendarPlan.plan(Arrays.asList(md,MonthDay.of(1,1)),minute,due+1,zone,"",""),date.plusDays(1));
            eq(CalendarPlan.plan(Arrays.asList(MonthDay.of(2,2)),minute,due,zone,key,""),LocalDate.of(2028,2,2));
        }
    }
    eq(Instant.ofEpochMilli(CalendarPlan.at(LocalDate.of(2026,3,8),150,ny)),Instant.parse("2026-03-08T07:30:00Z"));
    eq(Instant.ofEpochMilli(CalendarPlan.at(LocalDate.of(2026,11,1),90,ny)),Instant.parse("2026-11-01T05:30:00Z"));
    // All month/day combinations across a Gregorian cycle, including century exceptions.
    for(int y=2000;y<2400;y++)for(int n=1;n<=366;n++){
        MonthDay d=MonthDay.from(LocalDate.ofYearDay(2000,n));int day=d.getDayOfMonth();
        YearMonth m=YearMonth.of(y,d.getMonth());LocalDate expected=m.atDay(Math.min(day,m.lengthOfMonth()));
        eq(CalendarPlan.next(d,expected),expected);eq(CalendarPlan.next(d,expected.minusDays(1)),expected);
        m=m.plusYears(1);eq(CalendarPlan.next(d,expected.plusDays(1)),m.atDay(Math.min(day,m.lengthOfMonth())));
    }
    System.out.println("Passed "+checks+" calendar assertions");
 }
}