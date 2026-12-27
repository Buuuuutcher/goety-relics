package goetyrelics;
import java.util.*;
public final class CheckRecruitment {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    public static void main(String[] args) {
        for(int rank=0;rank<=2;rank++) {
            int[] counts=new int[5];
            int weapons=0;
            for(int roll=0;roll<100;roll++) {
                counts[Mustering.armor(rank,0,roll)]++;
                if(Mustering.offerWeapon(rank,true,roll))weapons++;
                check(!Mustering.offerWeapon(rank,false,roll));
                for(int original=0;original<=4;original++) {
                    int result=Mustering.armor(rank,original,roll);
                    check(result>=original && result<=4);
                    if(rank==0) check(result==original);
                }
            }
            int[][] expected={{100,0,0,0,0},{0,28,28,28,16},{0,22,22,22,34}};
            check(Arrays.equals(counts,expected[rank]));
            check(weapons==(rank==0?0:40));
            System.out.println(Arrays.toString(counts)+" weapon "+weapons);
        }
        for(int i=0;i<8;i++)check(Mustering.sacrifice((i&1)!=0,(i&2)!=0,(i&4)!=0)==(i==1));
        String m="goetyrelics:mandate";
        for(String id:List.of("goety:ring_of_the_forge","goety:ring_of_thirst")) {
            check(FusionRules.providers(id).containsAll(Set.of("muster","legion","mandate")));
        }
        for(String id:List.of("goety:ring_of_the_forge","goety:ring_of_thirst","goetyrelics:muster",
                              "goetyrelics:legion","goetyrelics:drum","goetyrelics:avarice")) {
            check(FusionRules.conflicts(m).contains(id) && FusionRules.conflicts(id).contains(m));
        }
        check(Mustering.FRAMES==2);
        System.out.println("rank, origin, provider and exclusion checks passed");
    }
}
