package marching.cubes.world;

import java.util.function.Consumer;

import org.joml.Vector3f;

import marching.cubes.world.Octree.OctreeNode;

/**
 * @author Alfredo
 * 
 */
public sealed interface IOctree permits Octree {

  /**
   * 
   * @return the length of the edge of our root node calculated with the chunk length and the node's level 
   * of detail.
   */
  int getEdgeLength();

  /**
   * 
   *  @return a copy of a vector with coordinates to the origin of the octree 
   */
  Vector3f getOrigin();

  /**
   * 
   * @return a copy of a vector with coordinates to the origin of the octree 
   */
  int getNodeCount();

  /**
   * 
   * uses recursive helper function to free each node in the tree and clear it completely.
   * @param action -takes care of allowing the program to process the node
   */
  void free(Consumer<OctreeNode> action);

  /**
   * traverses the entire octree to find the nodes it will render by checking who collides with the camera
   * using the helper function.
   * @param camPos  - camera position coordinates in the world 
   * @param renderDistance  - camera aabb edge length/area it can see
   * @param action - processes the node
   */
  void traverse(Vector3f camPos, float renderDistance, Consumer<OctreeNode> action);

  /**
   * uses helper function to handle rendering/increasing LOD for the octree nodes.
   * @param camPos - camera position coordinates
   * @param renderDistance - camera aabb edge length/ area it sees
   * @param action - action taken on nodes (accept)
   */
  void grow(Vector3f camPos, float renderDistance, Consumer<OctreeNode> action);
}
