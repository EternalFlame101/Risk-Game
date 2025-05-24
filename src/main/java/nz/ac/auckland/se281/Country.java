package nz.ac.auckland.se281;

import java.util.Set;
import java.util.LinkedHashSet;

public class Country {
  private String name;
  private String continent;
  private int fuel_cost;
  private Set<Country> neighbours;

  public Country(String name, String continent, int fuel_cost) {
    this.name = name;
    this.continent = continent;
    this.fuel_cost = fuel_cost;
    this.neighbours = new LinkedHashSet<>();
  }

  public String getName() {
    return name;
  }

  public String getContinent() {
    return continent;
  }

  public int getFuelCost() {
    return fuel_cost;
  }

  public Set<Country> getNeighbours() {
    return neighbours;
  }

  @Override
  public String toString() {
    return "Country{"
        + "name='"
        + name
        + '\''
        + ", continent='"
        + continent
        + '\''
        + ", fuel_cost="
        + fuel_cost
        + '}';
  }

  @Override
  public int hashCode() {
    int result = name.hashCode();
    result = 31 * result + continent.hashCode();
    result = 31 * result + fuel_cost;
    return result;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (!(obj instanceof Country)) return false;
    Country other = (Country) obj;
    return name.equals(other.name)
        && continent.equals(other.continent)
        && fuel_cost == other.fuel_cost;
  }
}
