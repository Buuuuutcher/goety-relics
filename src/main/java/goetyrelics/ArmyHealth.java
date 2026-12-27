package goetyrelics;

final class ArmyHealth {
 static float scale(float hp,float before,float after){
  if(hp<=0 || before<=0 || after<=0 || before==after)return hp;
  if(hp>=before)return after;
  return (float)((double)hp*after/before);
 }
}
