package marching.cubes.world;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import org.joml.Vector3f;

/**
 * @author Alfredo
 * 
 */
public non-sealed class Octree implements IOctree {

  public static class OctreeNode {
    public static final int CHUNK_LENGTH = 16; // Voxels

    public int lod;
    public int size;
    public Vector3f position;
    public volatile OctreeNode[] children;
    public volatile ChunkModel model;
    public AtomicBoolean pending = new AtomicBoolean(false); // Don't touch
    public OctreeNode(){}

    
    public boolean isLeaf() {
      return children==null;
    }
 /**
     * checks wether or not a node intersects with the camera's area
     * that it can see by converting the camera's edge length
     * and calculating if each coordinate overlaps in a 3d plane.
     * @param center - central coordinates of the camera's AABB 
     * @param edge - edge length of camera's aabb/ area it sees
     * @return true if it collides, false if the node does not collide
     */
   
    public boolean collides(Vector3f center, float edge) {
      float esquinacam= CHUNK_LENGTH*edge;
      float midcam=0.5f*esquinacam;
      float Xarbol= size+position.x;
      float Xarbol2= position.x;
      float xcampos= midcam+center.x;
      float xcampos2= center.x-midcam;

      float Yarbol= size+position.y;
      float Yarbol2= position.y;
      float ycampos= midcam+center.y;
      float ycampos2= center.y-midcam;

      float Zarbol= size+position.z;
      float Zarbol2= position.z;
      float zcampos= midcam+center.z;
      float zcampos2= center.z-midcam;
      return !(xcampos<=Xarbol2||xcampos2 >=Xarbol) && !(ycampos<=Yarbol2||ycampos2 >=Yarbol)&& !(zcampos<=Zarbol2||zcampos2 >=Zarbol);

    }
  }

  /**
 * Octree properties:
 * @param root represents the node at the top of the tree itself.
 * @param maxLodDepth represents the maximum level of detail depth for the octree.
 * @param nodos represents the total amount of tree nodes.
 * @param origin represents a vector with (x,y,z) values using world coordinates for an octree
 */

  private volatile OctreeNode root=null;
  private int maxLodDepth;
  private Vector3f origin;
  private volatile int nodos =0;
  public Octree(Vector3f origin, int maxLodDepth) {
    this.root=null;
    this.maxLodDepth= Math.max(0,maxLodDepth);
    this.origin = new Vector3f(origin);
    this.nodos =0;
  }

  
  public int getEdgeLength() {
  int edge= OctreeNode.CHUNK_LENGTH;
  for (int i = 0; i < maxLodDepth; i++) {edge*=2;}
  return edge;
  }

  

  public Vector3f getOrigin() {
    return new Vector3f(origin);
  }

  
  public int getNodeCount() {
return nodos;}

/**
 * recursive helper function for the free function that clears each node in the octree to free resources.
 * @param action -takes care of allowing the program to process the node
 * @param N -target/current octree node
 */

private void helpfree(Consumer<OctreeNode> action,OctreeNode N){
  if(N==null){return;}
  OctreeNode[] treechildren=N.children;
  if(treechildren !=null){
    int i =0;
    while(i < treechildren.length){if(treechildren[i]!=null){helpfree(action,treechildren[i]);
        treechildren[i]=null;} i++;}
      N.children=null;
  }
  if(action!=null){try{action.accept(N);} catch(Exception x){}}

}



  public void free(Consumer<OctreeNode> action) {
    if(root==null){return;}
    helpfree(action,root);
    nodos=0;
    root=null;
  }

  

  
  /**
   * recursive helper function for the traverse function that checks wether or not a node collides or not.
   * If it collides, we will traverse and descend, and if it doesnt, it simply accepts the node and wont descend anymore.
   * @param action - handles processing/accepting the node
   * @param edge - cam aabb edge length/area it can see
   * @param cpos - campera position
   * @param N - current octree node
   */

   private void helptraverse(Consumer<OctreeNode> action, float edge, Vector3f cpos, OctreeNode N) {
    if (N == null){return;}
    boolean colision = N.collides(cpos, edge);
    if(colision){if (N.children != null) {int i = 0;
      while (i < N.children.length) {
      helptraverse(action, edge, cpos, N.children[i]);i++;}} 
    else {if (action != null) {action.accept(N);}}}
    else {if (action != null) {action.accept(N);}}
}


   public void traverse(Vector3f camPos, float aabbEdge, Consumer<OctreeNode> action) {
    if(root==null){return;}
    helptraverse(action, aabbEdge, camPos,root);
  }


   /**
   * recursive helper function for grow that manages dividing/splitting the octree. 
   * It checks if a node collides with the camera and checks its level of detail.
   * If it collides and its level of detail is greater than zero, it will split
   * the node and will create 8 children, then proceed to check each child recursively.
   * If it doesnt collide or if its a leaf, the action will accept it and it will stop recursing into those nodes.
   * 
   * @param camera - camera position
   * @param N - current octree node
   * @param nodeaction - action that handles accepting/stopping the recursion of the node
   * @param camedge - area seen by camera/aabb edge length
   */
  public void helpgrow(Vector3f camera,OctreeNode N, Consumer<OctreeNode>nodeaction,float camedge){
    if(N==null){return;}
    boolean colisionnodo = N.collides(camera,camedge);
    if(colisionnodo==false){if(nodeaction!=null){nodeaction.accept(N);}return;}
    if(N.lod==0){if(nodeaction!=null){nodeaction.accept(N);}return;}

    if(N.children==null){N.children=new OctreeNode[8];
      int childrenindex=0;
      int detalle = N.lod-1;
      int childrensize=N.size/2;
      int octreeZ =0;
      while(octreeZ <=1){
        int octreeY=0;
        while(octreeY<=1){
          int octreeX =0;
          while(octreeX<=1){
            OctreeNode auxoctree = new OctreeNode();
            auxoctree.pending=new AtomicBoolean(false);
            auxoctree.children =null;
            auxoctree.model=null;
            auxoctree.lod=detalle;
            auxoctree.size=childrensize;
            float xpos = N.position.x + octreeX*childrensize;
            float ypos= N.position.y + octreeY*childrensize;
            float zpos= N.position.z+octreeZ*childrensize;
            auxoctree.position= new Vector3f(xpos,ypos,zpos);
            N.children[childrenindex] = auxoctree;
            childrenindex++;
            octreeX++;}
          octreeY++;}
        octreeZ++;}
        nodos+=8;
    }
    int k = 0;
    while (k < N.children.length){helpgrow(camera, N.children[k], nodeaction, camedge);k++;}
  }


    public void grow(Vector3f camPos, float aabbEdge, Consumer<OctreeNode> action) {
    if(root==null){root=new OctreeNode();
      root.children=null;
      root.model=null;
      root.position=new Vector3f(origin);
      root.lod=maxLodDepth;
      root.size=(int)(Math.pow(2,root.lod)*OctreeNode.CHUNK_LENGTH);
      nodos=1;
      root.pending=new AtomicBoolean(false);
    }helpgrow(camPos, root,action,aabbEdge);
  }
}