package nz.ac.auckland.se281;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class MapGraph {
  private Map<Country, List<Country>> countries;

  public MapGraph() {
    this.countries = new HashMap<>();
  }

  /**
   * Retrieves a Country object by its name.
   *
   * @param name the name of the country to retrieve
   * @return the Country object if found, or null if not found
   */
  public Country getCountryByName(String name) {
    for (Country country : countries.keySet()) {
      if (country.getName().equals(name)) {
        return country;
      }
    }
    return null; // Country not found
  }

  public void addCountry(Country country) {
    countries.putIfAbsent(country, new ArrayList<>());
  }

  public void addAdjacency(Country country1, Country country2) {
    addCountry(country1);
    addCountry(country2);

    countries.get(country1).add(country2);
    countries.get(country2).add(country1);

    // Update the neighbours list in each Country object
    country1.getNeighbours().add(country2);
  }

  public List<Country> findFastestRoute(Country startCountry, Country destinationCountry) {
    // Map to track the parent of each country (used to reconstruct the path)
    List<Country> path = new ArrayList<>();
    // Queue for BFS traversal
    Queue<List<Country>> queue = new LinkedList<>();
    // Set to track visited countries
    Set<Country> visited = new HashSet<>();

    // Initialize the BFS
    List<Country> startPath = new ArrayList<>();
    startPath.add(startCountry); // Start with the initial country in the path
    queue.add(startPath); // Add the initial path (containing only the start country)
    visited.add(startCountry);

    // Perform BFS to find the fastest path
    while (!queue.isEmpty()) {
      List<Country> currentPath = queue.remove();
      Country currentCountry = currentPath.get(currentPath.size() - 1);

      // If we reached the destination country, return the path
      if (currentCountry.equals(destinationCountry)) {
        return currentPath; // Return the path to the destination country
      }

      // Explore the neighbours of the current country
      for (Country neighbour : countries.get(currentCountry)) {
        if (!visited.contains(neighbour)) {
          visited.add(neighbour); // Mark the neighbour as visited

          List<Country> newPath = new ArrayList<>(currentPath); // Create a new path
          newPath.add(neighbour); // Add the neighbour to the new path
          queue.add(newPath); // Add the new path to the queue
        }
      }
    }

    return path;
  }
}
