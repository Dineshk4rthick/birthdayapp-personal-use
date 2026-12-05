package app.daywish.birthdays;
import java.time.*;

final class CalendarPlan {
    static LocalDate next(MonthDay birthday, LocalDate start) {
        LocalDate date=birthday.atYear(start.getYear()); // Feb 29 maps to Feb 28 in ordinary years.
        return date.isBefore(start)?birthday.atYear(start.getYear()+1):date;
    }
    static long at(LocalDate date,int minutes,ZoneId zone) {
        return date.atTime(minutes/60,minutes%60).atZone(zone).toInstant().toEpochMilli();
    }
    static LocalDate plan(Iterable<MonthDay> dates, int minute, long now, ZoneId zone, String pending, String sent) {
        LocalDate today=Instant.ofEpochMilli(now).atZone(zone).toLocalDate();
        boolean skip=today.toString().equals(sent) ||
            (at(today,minute,zone)<now && !today.toString().equals(pending));
        LocalDate from=skip?today.plusDays(1):today, best=null;
        for(MonthDay d:dates){LocalDate n=next(d,from); if(best==null||n.isBefore(best))best=n;}
        return best;
    }
}
