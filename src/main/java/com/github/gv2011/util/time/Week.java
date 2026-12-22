package com.github.gv2011.util.time;

import static com.github.gv2011.util.Verify.verify;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.IsoFields;
import java.time.temporal.WeekFields;
import java.util.Comparator;

import com.github.gv2011.util.StringUtils;
import com.github.gv2011.util.XStream;
import com.github.gv2011.util.tstr.AbstractTypedString;

public final class Week extends AbstractTypedString<Week>{

  private final int year;
  private final int week;

  public static Comparator<Week> COMPARATOR = Comparator.comparing(Week::year).thenComparing(Week::number);

  public static Week week(final int year, final int number){
    return new Week(year, number);
  }

  public static Week week(final Instant instant, final ZoneId timeZone) {
    return week(LocalDate.ofInstant(instant, timeZone));
  }

  public static Week week(final LocalDate date){
    return new Week(date);
  }

  public static Week now(final ZoneId timeZone) {
    return week(LocalDate.now(timeZone));
  }


  Week(final int year, final int week){
    this.year = verify(year, y->y>=1000 && y<=9999);
    this.week = verify(week, w->w>=1 && w<=TimeUtils.numberOfWeeks(year));
  }


  Week(final LocalDate date){
    year = date.get(IsoFields.WEEK_BASED_YEAR);
    week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
  }

  @Override
  public Week self() {
    return this;
  }

  @Override
  public Class<Week> clazz() {
    return Week.class;
  }

  @Override
  public String toString() {
    return year+"-"+StringUtils.alignRight(Integer.toString(week), 2, '0');
  }

  public int year(){return year;}

  public int number(){return week;}

  public LocalDate firstDay(){
    return LocalDate.of(year, 1, 4) // 4 Jan is always in given year
      .with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, week)
      .with(WeekFields.ISO.dayOfWeek(), DayOfWeek.MONDAY.getValue())
    ;
  }

  public Week next(){
    return week < TimeUtils.numberOfWeeks(year)
      ? new Week(year, week+1)
      : new Week(year+1, 1)
    ;
  }

  public Week previous(){
    return week > 1
      ? new Week(year, week-1)
      : new Week(year-1, TimeUtils.numberOfWeeks(year-1))
    ;
  }

  public XStream<Week> stream(){
    return stream(false);
  }

  public XStream<Week> stream(final boolean down){
    return XStream.iterate(
      this,
      week -> down ? week.previous() : week.next()
    );
  }

  public boolean isBefore(final Week other) {
    return compareTo(other)<0;
  }

  public boolean isAfter(final Week other) {
    return compareTo(other)>0;
  }

  @Override
  public int compareWithOtherOfSameType(final Week other) {
    return COMPARATOR.compare(this, other);
  }



}
