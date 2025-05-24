package nz.ac.auckland.se281;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
}
