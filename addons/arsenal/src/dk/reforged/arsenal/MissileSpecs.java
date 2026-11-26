package dk.reforged.arsenal;

import ua.zentix.incoming.strike.*;

public final class MissileSpecs {
    private MissileSpecs(){}
    public static final int COUNT=8;
    public static boolean odin(WeaponType w){return ours(w)&&w.id()==12;}
    public static boolean ours(WeaponType w){return w.id()>=6&&w.id()<=13&&w.getSerializedName().startsWith("reforged_");}
    public static WeaponType weapon(int variant){return WeaponType.byId(6+variant);}
    // Gameplay tuning in Incoming's conventional-blast scale, not nuclear yield.
    public static final double[] CHARGES={2400,2423,180,12000,1400,120,80,6000};
    public static WeaponSpec create(int variant){
        WeaponSpec s=WeaponSpec.MISSILE;var a=s.airframe();var old=a.article();double charge=CHARGES[variant];
        var article=new Article(old.dryMass(),old.launchMass(),old.length(),old.diameter(),old.span(),old.cda(),old.sustainer(),old.booster(),
            old.real(),old.impact(),new Article.Charge(charge,charge,old.warhead().caseMass(),old.warhead().diameter()),0,null);
        var air=new WeaponSpec.Airframe(()->Arsenal.MISSILES.get(variant).get(),a.gameCruise(),a.gameDive(),a.handling(),a.gameHeight(),a.clearance(),
            a.reliefLookahead(),a.noseLength(),a.health(),a.gameRange(),a.reachPad(),a.launchProfile(),a.gameVisibleLeg(),a.gameAttack(),a.noise(),a.radar(),article,a.ballistic());
        return new WeaponSpec(s.siren(),s.sirenSeconds(),s.salvo(),new WeaponSpec.Warhead(false,false,false),s.launch(),s.route(),s.tracking(),variant==6?null:s.rack(),
            s.blast(),false,s.confirmPitch(),air,null,new WeaponSpec.Munition(()->Arsenal.AMMO.get(variant).get(),1),null);
    }
}
