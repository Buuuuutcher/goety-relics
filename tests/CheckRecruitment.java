package goetyrelics;
import java.util.*;
public final class CheckRecruitment {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    public static void main(String[] args) {
        int[] rates={0,20,35,50}, diamonds={0,16,28,40};
        int[][] enchants={{100,0,0,0},{100,0,0,0},{70,30,0,0},{40,30,15,15}};
        for(int rank=0;rank<=3;rank++) {
            int[] counts=new int[4];
            int weapons=0;
            for(int roll=0;roll<100;roll++) {
                counts[Mustering.bonus(rank,roll).ordinal()]++;
                if(Mustering.offerWeapon(rank,true,roll))weapons++;
                check(!Mustering.offerWeapon(rank,false,roll));
            }
            check(Arrays.equals(counts,enchants[rank]));
            check(weapons==rates[rank] && weapons<=50);
            check(Mustering.diamond(rank)==diamonds[rank] && diamonds[rank]<=40);
            System.out.println("rank "+rank+" enchant "+Arrays.toString(counts)+" weapon "+weapons);
            if(rank==0)continue;
            for(double luck:new double[]{-1024,-1,0,1,5,8.1,10,1024}) {
                int threshold=Mustering.upgradeThreshold(rank,true,luck);
                int[] armor=new int[5];
                for(int roll=0;roll<Mustering.SCALE;roll++) {
                    int tier=Mustering.armor(0,threshold,roll);
                    armor[tier]++;
                    check(Mustering.armor(3,threshold,roll)>=3);
                    check(Mustering.armor(4,threshold,roll)==4);
                }
                check(armor[0]==0 && armor[4]==threshold);
                check(Math.abs(armor[1]-armor[3])<=1);
                double step=Math.max(0,Math.min(0.5,0.095+luck*0.05));
                double natural=Math.pow(step,3)/2;
                double total=natural+(1-natural)*armor[4]/Mustering.SCALE;
                check(total<=0.40+1e-12 && Math.abs(total-diamonds[rank]/100.0)<0.0000011);
                check(Mustering.upgradeThreshold(rank,false,luck)==Mustering.upgradeThreshold(rank,true,0));
            }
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
