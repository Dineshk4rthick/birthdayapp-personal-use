package app.daywish.birthdays;

import android.content.*;
import java.time.*;
import java.util.*;
import org.json.*;

final class Book {
    static final int[] DEFAULT={540,780,1140};
    static final String[] SLOTS={"Morning","Afternoon","Evening"};
    static class Friend {
        final String id,name; final MonthDay date;
        Friend(String id,String name,int m,int d){
            this.id=UUID.fromString(id).toString(); this.name=name.trim(); date=MonthDay.of(m,d);
            if(this.name.isEmpty()||this.name.length()>80||this.name.matches("(?s).*\\p{Cntrl}.*"))throw new IllegalArgumentException();
        }
    }
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("book",0);}
    static int minute(Context c,int i){return prefs(c).getInt("time"+i,DEFAULT[i]);}
    static ArrayList<Friend> parse(String s) throws JSONException {
        JSONObject root=new JSONObject(s);
        if(!"daywish.1".equals(root.get("format")))throw new IllegalArgumentException();
        JSONArray a=root.getJSONArray("friends");
        if(a.length()>2000)throw new IllegalArgumentException();
        HashSet<String> ids=new HashSet<>();
        ArrayList<Friend> result=new ArrayList<>();
        for(int i=0;i<a.length();i++){
            JSONObject f=a.getJSONObject(i);
            Friend v=new Friend((String)f.get("id"),(String)f.get("name"),(Integer)f.get("month"),(Integer)f.get("day"));
            if(!ids.add(v.id))throw new IllegalArgumentException();
            result.add(v);
        }return result;
    }
    static String json(List<Friend> list) {
        try {
            JSONArray a=new JSONArray();
            for(Friend f:list)a.put(new JSONObject().put("id",f.id).put("name",f.name).put("month",f.date.getMonthValue()).put("day",f.date.getDayOfMonth()));
            return new JSONObject().put("format","daywish.1").put("friends",a).toString();
        }catch(JSONException e){throw new IllegalStateException(e);}
    }
    static ArrayList<Friend> read(Context c){
        String s=prefs(c).getString("friends",null);
        try{return s==null?new ArrayList<>():parse(s);}catch(JSONException e){throw new IllegalStateException(e);}
    }
    static boolean save(Context c,ArrayList<Friend> list){
        if(list.size()>2000)return false;
        boolean ok=prefs(c).edit().putString("friends",json(list)).commit();
        Reminders.sync(c);
        return ok;
    }
}