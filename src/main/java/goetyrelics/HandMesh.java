package goetyrelics;

// Generated from artwork/SpectralHand.bbmodel by artwork/export_hand.py
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;

final class HandMesh {
 static ModelPart bake(){
  var mesh=new MeshDefinition();
  var root=mesh.m_171576_();
  var palm=root.m_171599_("palm",CubeListBuilder.m_171558_()
    .m_171514_(0,0).m_171481_(-5f,-4f,-1.5f,10f,8f,3f)
    .m_171514_(26,0).m_171481_(-3.5f,4f,-1f,7f,3f,2f)
    .m_171514_(0,12).m_171481_(-5f,6f,-2.5f,10f,4f,5f)
    .m_171514_(0,22).m_171481_(-5.5f,9f,-3f,11f,1f,6f)
    .m_171514_(0,22).m_171481_(-5.5f,6f,-3f,11f,1f,6f)
    .m_171514_(34,12).m_171481_(-2f,6f,-3.5f,4f,4f,1f)
    .m_171514_(44,12).m_171481_(-1f,7f,-4.2f,2f,2f,1f)
    .m_171514_(52,12).m_171481_(-3.75f,-3f,-2.05f,1f,6f,1f)
    .m_171514_(52,12).m_171481_(2.75f,-3f,-2.05f,1f,6f,1f)
    .m_171514_(34,12).m_171481_(-2f,6f,2.5f,4f,4f,1f)
    .m_171514_(44,12).m_171481_(-1f,7f,3.2f,2f,2f,1f)
    .m_171514_(52,12).m_171481_(-3.75f,-3f,1.05f,1f,6f,1f)
    .m_171514_(52,12).m_171481_(2.75f,-3f,1.05f,1f,6f,1f)
    ,PartPose.m_171423_(0f,0f,0f,0f,0f,0f));
  var joint0_0=palm.m_171599_("joint0_0",CubeListBuilder.m_171558_()
    .m_171514_(0,52).m_171481_(-1f,-4f,-1f,2f,4f,2f)
    ,PartPose.m_171423_(-4f,-3.7f,0f,-0.139626f,0f,-0.342085f));
  var joint0_1=joint0_0.m_171599_("joint0_1",CubeListBuilder.m_171558_()
    .m_171514_(10,52).m_171481_(-1f,-3f,-1f,2f,3f,2f)
    ,PartPose.m_171423_(0f,-3.8f,0f,-0.366519f,0f,0f));
  var joint0_2=joint0_1.m_171599_("joint0_2",CubeListBuilder.m_171558_()
    .m_171514_(20,52).m_171481_(-1f,-2f,-1f,2f,2f,2f)
    .m_171514_(36,38).m_171481_(-0.5f,-2.8f,0f,1f,1f,2f)
    ,PartPose.m_171423_(0f,-2.8f,0f,-0.523599f,0f,0f));
  var joint1_0=palm.m_171599_("joint1_0",CubeListBuilder.m_171558_()
    .m_171514_(0,57).m_171481_(-1f,-5f,-1f,2f,5f,2f)
    ,PartPose.m_171423_(-1.35f,-3.8f,0f,-0.139626f,0f,-0.122173f));
  var joint1_1=joint1_0.m_171599_("joint1_1",CubeListBuilder.m_171558_()
    .m_171514_(10,57).m_171481_(-1f,-3f,-1f,2f,3f,2f)
    ,PartPose.m_171423_(0f,-4.8f,0f,-0.366519f,0f,0f));
  var joint1_2=joint1_1.m_171599_("joint1_2",CubeListBuilder.m_171558_()
    .m_171514_(20,57).m_171481_(-1f,-2f,-1f,2f,2f,2f)
    .m_171514_(36,38).m_171481_(-0.5f,-2.8f,0f,1f,1f,2f)
    ,PartPose.m_171423_(0f,-2.8f,0f,-0.523599f,0f,0f));
  var joint2_0=palm.m_171599_("joint2_0",CubeListBuilder.m_171558_()
    .m_171514_(0,52).m_171481_(-1f,-4f,-1f,2f,4f,2f)
    ,PartPose.m_171423_(1.35f,-3.7f,0f,-0.139626f,0f,0.122173f));
  var joint2_1=joint2_0.m_171599_("joint2_1",CubeListBuilder.m_171558_()
    .m_171514_(10,52).m_171481_(-1f,-3f,-1f,2f,3f,2f)
    ,PartPose.m_171423_(0f,-3.8f,0f,-0.366519f,0f,0f));
  var joint2_2=joint2_1.m_171599_("joint2_2",CubeListBuilder.m_171558_()
    .m_171514_(20,52).m_171481_(-1f,-2f,-1f,2f,2f,2f)
    .m_171514_(36,38).m_171481_(-0.5f,-2.8f,0f,1f,1f,2f)
    ,PartPose.m_171423_(0f,-2.8f,0f,-0.523599f,0f,0f));
  var joint3_0=palm.m_171599_("joint3_0",CubeListBuilder.m_171558_()
    .m_171514_(0,47).m_171481_(-1f,-3f,-1f,2f,3f,2f)
    ,PartPose.m_171423_(4f,-3.4f,0f,-0.139626f,0f,0.366519f));
  var joint3_1=joint3_0.m_171599_("joint3_1",CubeListBuilder.m_171558_()
    .m_171514_(10,47).m_171481_(-1f,-3f,-1f,2f,3f,2f)
    ,PartPose.m_171423_(0f,-2.8f,0f,-0.366519f,0f,0f));
  var joint3_2=joint3_1.m_171599_("joint3_2",CubeListBuilder.m_171558_()
    .m_171514_(20,47).m_171481_(-1f,-2f,-1f,2f,2f,2f)
    .m_171514_(36,38).m_171481_(-0.5f,-2.8f,0f,1f,1f,2f)
    ,PartPose.m_171423_(0f,-2.8f,0f,-0.523599f,0f,0f));
  var joint4_0=palm.m_171599_("joint4_0",CubeListBuilder.m_171558_()
    .m_171514_(0,52).m_171481_(-1f,-4f,-1f,2f,4f,2f)
    ,PartPose.m_171423_(-4.5f,2f,1f,-0.383972f,-0.663225f,-0.907571f));
  var joint4_1=joint4_0.m_171599_("joint4_1",CubeListBuilder.m_171558_()
    .m_171514_(10,52).m_171481_(-1f,-3f,-1f,2f,3f,2f)
    ,PartPose.m_171423_(0f,-3.8f,0f,-0.558505f,0f,0.331613f));
  var joint4_2=joint4_1.m_171599_("joint4_2",CubeListBuilder.m_171558_()
    .m_171514_(20,52).m_171481_(-1f,-2f,-1f,2f,2f,2f)
    .m_171514_(36,38).m_171481_(-0.5f,-2.8f,0f,1f,1f,2f)
    ,PartPose.m_171423_(0f,-2.8f,0f,-0.785398f,0f,0.314159f));
  return LayerDefinition.m_171565_(mesh,64,64).m_171564_();
 }
}
