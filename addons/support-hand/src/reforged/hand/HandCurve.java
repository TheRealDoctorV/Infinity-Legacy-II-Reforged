package reforged.hand;

import com.mojang.blaze3d.vertex.*;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.List;

public record HandCurve(Vector3f elbow, Vector3f hand) {
    // Both fields are scoped to a render-thread call. The queued TaCZ hand retains its own curve.
    public static HandCurve pending, drawing;
    static float handWeight(float y) { return Math.max(0f, (y - 6f) / 5f); }
    static float elbowWeight(float y) { return y <= 6f ? Math.max(0f, y / 6f) : 1f - handWeight(y); }
    private record Point(float x,float y,float z,float u,float v) {
        Point at(Point b,float t){
            return new Point(x+(b.x-x)*t,y+(b.y-y)*t,z+(b.z-z)*t,u+(b.u-u)*t,v+(b.v-v)*t);
        }
    }
    // Capture vanilla polygons once so arm and outer sleeve keep their exact UV layout and winding.
    public static final class Mesh implements VertexConsumer {
        private final List<Point[]> faces=new ArrayList<>(6);
        private Point[] face=new Point[4];
        private int n;
        private float x,y,z;
        public VertexConsumer addVertex(float x,float y,float z){this.x=x;this.y=y;this.z=z;return this;}
        public VertexConsumer setUv(float u,float v){
            face[n++]=new Point(x,y,z,u,v);
            if(n==4){faces.add(face);face=new Point[4];n=0;}
            return this;
        }
        public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        public VertexConsumer setUv1(int u,int v){return this;}
        public VertexConsumer setUv2(int u,int v){return this;}
        public VertexConsumer setNormal(float x,float y,float z){return this;}
    }
    private Vector3f point(Point p,float top){
        float y = p.y * 16 - top;
        return new Vector3f(p.x, p.y, p.z)
                .fma(elbowWeight(y) / 16f, elbow)
                .fma(handWeight(y) / 16f, hand);
    }
    private void quad(Point[] q,float top,PoseStack.Pose pose,VertexConsumer sink,int light,int overlay,int color){
        var a=point(q[0],top);
        var b=point(q[1],top);
        var c=point(q[2],top);
        var normal=b.sub(a,new Vector3f()).cross(c.sub(a,new Vector3f())).normalize();
        pose.transformNormal(normal,normal);
        for(var p:q){
            var v=pose.pose().transformPosition(point(p,top));
            sink.addVertex(v.x,v.y,v.z,color,p.u,p.v,overlay,light,normal.x,normal.y,normal.z);
        }
    }
    public void draw(Mesh mesh,float top,PoseStack.Pose pose,VertexConsumer sink,int light,int overlay,int color){
        for(var face:mesh.faces){
            int i=0;
            while(i<4 && face[i].y>=face[(i+1)%4].y)i++;
            if(i==4){quad(face,top,pose,sink,light,overlay,color);continue;}
            Point a=face[i],b=face[(i+1)%4],c=face[(i+2)%4],d=face[(i+3)%4];
            float last=0;
            for(float split:new float[]{top,top+6,b.y*16}){
                float end=Math.clamp((split/16-a.y)/(b.y-a.y),0f,1f);
                if(end>last){
                    quad(new Point[]{a.at(b,last),a.at(b,end),d.at(c,end),d.at(c,last)},top,pose,sink,light,overlay,color);
                    last=end;
                }
            }
        }
    }
}
