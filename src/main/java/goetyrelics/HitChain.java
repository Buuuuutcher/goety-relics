package goetyrelics;

import java.util.HashSet;
import java.util.Set;

/** An attack/critical event identifies a swing. Only resolved damage advances it. */
final class HitChain {
 private int tick,charge;
 private final Set<Integer> swings=new HashSet<>(),counted=new HashSet<>();

 private void advance(int now){
  if(tick==now)return;
  tick=now;
  swings.clear();
  counted.clear();
 }
 void attack(int now,int target){
  advance(now);
  swings.add(target);
 }
 boolean aimedAt(int now,int target){
  return tick==now&&swings.contains(target);
 }
 boolean hit(int now,int target,int threshold,boolean lethal){
  advance(now);
  if(!counted.add(target))return false;
  if(charge<threshold)charge++;
  // A lethal critical must not spend a hand that has no living target.
  if(charge<threshold||lethal)return false;
  charge=0;
  return true;
 }
}
