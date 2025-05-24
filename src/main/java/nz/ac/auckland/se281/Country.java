package nz.ac.auckland.se281;

import java.util.List;
import java.util.ArrayList;

public class Country {
  private String name;
  private String continent;
  private int fuelCost;
  private List<Country> neighbours;

  /**
   * Constructs a Country object with the specified name, continent, and fuel cost.
   *
   * @param name the name of the country
   * @param continent the continent where the country is located
   * @param fuel_cost the fuel cost associated with the country
   */
  public Country(String name, String continent, int fuelCost) {
    this.name = name;
    this.continent = continent;
    this.fuelCost = fuelCost;
    this.neighbours = new ArrayList<>();
  }

  public String getName() {
    return name;
  }

  public String getContinent() {
    return continent;
  }

  public int getFuelCost() {
    return fuelCost;
  }

  public List<Country> getNeighbours() {
    return neighbours;
  }

  // Overrides the toString method to provide a string representation of the Country object.
  @Override
  public String toString() {
    return "Country{"
        + "Name ='"
        + name // Use single quotes for string representation
        + '\''
        + ", Continent ='"
        + continent // Use single quotes for string representation
        + '\''
        + ", Fuel Cost ="
        + fuelCost // Use camelCase for fuel cost
        + '}';
  }

  @Override
  public int hashCode() {
    int result = name.hashCode();
    result = 31 * result + continent.hashCode();
    result = 31 * result + fuelCost;
    return result;
  }

  // Overrides the equals method to compare Country objects based on their name, continent, and fuel
  // cost.
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true; // Check if the same object reference
    }
    if (!(obj instanceof Country) || obj == null) {
      return false; // Check if the object is not a Country or is null
    }

    Country other = (Country) obj;
    return name.equals(other.name)
        && continent.equals(other.continent)
        && fuelCost == other.fuelCost;
  }
}
