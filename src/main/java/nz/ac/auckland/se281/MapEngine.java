package nz.ac.auckland.se281;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;

/** This class is the main entry point. */
public class MapEngine {
  private MapGraph mapGraph;

  public MapEngine() {
    // add other code here if you want
    mapGraph = new MapGraph();
    loadMap(); // keep this mehtod invocation
  }

  /** invoked one time only when constracting the MapEngine class. */
  private void loadMap() {

    List<String> countries = Utils.readCountries();
    List<String> adjacencies = Utils.readAdjacencies();

    // First process the countries
    for (String countryLine : countries) {
      String[] parts = countryLine.split(",");
      String name = parts[0];
      String continent = parts[1];
      int fuelCost = Integer.parseInt(parts[2]);

      // Create a Country object and add it to the graph
      Country country = new Country(name, continent, fuelCost);
      mapGraph.addCountry(country);
    }

    // Now process the adjacencies
    for (String adjacencyLine : adjacencies) {
      String[] parts = adjacencyLine.split(",");
      Country country1 = mapGraph.getCountryByName(parts[0]);

      for (int i = 1; i < parts.length; i++) {
        Country country2 = mapGraph.getCountryByName(parts[i]);
        mapGraph.addAdjacency(country1, country2);
      }
    }
  }

  /** this method is invoked when the user run the command info-country. */
  public void showInfoCountry() {
    Scanner scanner = Utils.scanner;
    Country country = null;

    // Keep asking for a valid country until the user provides one
    while (country == null) {
      try {
        MessageCli.INSERT_COUNTRY.printMessage();
        String countryName = scanner.nextLine().trim();
        countryName = Utils.capitalizeFirstLetterOfEachWord(countryName);

        country = validateCountryName(countryName); // Validate the country name
      } catch (InvalidCountryName e) {
        // If the country is invalid, print an error message and continue the loop
        MessageCli.INVALID_COUNTRY.printMessage(e.getMessage());
      }
    }

    String continent = country.getContinent();
    int fuelCost = country.getFuelCost();
    List<Country> neighbours = country.getNeighbours();

    // Format the neighbours list
    StringBuilder neighboursBuilder =
        displayListFormatter(neighbours, neighbour -> neighbour.getName());

    MessageCli.COUNTRY_INFO.printMessage(
        country.getName(), continent, String.valueOf(fuelCost), neighboursBuilder.toString());
  }

  /**
   * Validates the country name by checking if it exists in the graph.
   *
   * @param countryName The name of the country to validate
   * @return The Country object if the name is valid
   * @throws IllegalArgumentException If the country name is invalid
   */
  public Country validateCountryName(String countryName) {
    Country country = mapGraph.getCountryByName(countryName);
    if (country == null) {
      throw new InvalidCountryName(countryName); // Throw exception if the country is invalid
    }
    return country; // Return the valid Country object
  }

  /** Custom exception to indicate that a country name is invalid. */
  public class InvalidCountryName extends IllegalArgumentException {
    public InvalidCountryName(String countryName) {
      super(countryName);
    }
  }

  /** this method is invoked when the user run the command route. */
  public void showRoute() {
    Scanner scanner = Utils.scanner;
    Country startCountry = null;
    Country endCountry = null;

    // Keep asking for a valid country until the user provides one
    while (startCountry == null) {
      try {
        MessageCli.INSERT_SOURCE.printMessage();
        String startCountryName = scanner.nextLine().trim();
        startCountryName = Utils.capitalizeFirstLetterOfEachWord(startCountryName);

        startCountry = validateCountryName(startCountryName); // Validate the country name
      } catch (InvalidCountryName e) {
        // If the country is invalid, print an error message and continue the loop
        MessageCli.INVALID_COUNTRY.printMessage(e.getMessage());
      }
    }

    // Keep asking for a valid country until the user provides one
    while (endCountry == null) {
      try {
        MessageCli.INSERT_SOURCE.printMessage();
        String endCountryName = scanner.nextLine().trim();
        endCountryName = Utils.capitalizeFirstLetterOfEachWord(endCountryName);

        endCountry = validateCountryName(endCountryName); // Validate the country name
      } catch (InvalidCountryName e) {
        // If the country is invalid, print an error message and continue the loop
        MessageCli.INVALID_COUNTRY.printMessage(e.getMessage());
      }
    }

    // Check if the start and end countries are the same
    if (startCountry.equals(endCountry)) {
      MessageCli.NO_CROSSBORDER_TRAVEL.printMessage();
      return; // Exit the method if no cross-border travel is needed
    }

    // Find the route between the two countries
    List<Country> route = mapGraph.findFastestRoute(startCountry, endCountry);

    StringBuilder routeBuilder = displayListFormatter(route, country -> country.getName());

    MessageCli.ROUTE_INFO.printMessage(routeBuilder.toString());

    // Calculate the total fuel cost for the route
    int asiaFuelCost = 0;
    int africaFuelCost = 0;
    int europeFuelCost = 0;
    int northAmericaFuelCost = 0;
    int southAmericaFuelCost = 0;
    int australiaFuelCost = 0;

    for (Country country : route) {
      String continent = country.getContinent();

      // Skip the fuel cost for the start and end countries
      if (!country.equals(startCountry) && !country.equals(endCountry)) {
        switch (continent.toLowerCase()) {
          case "asia":
            asiaFuelCost += country.getFuelCost();
            break;
          case "africa":
            africaFuelCost += country.getFuelCost();
            break;
          case "europe":
            europeFuelCost += country.getFuelCost();
            break;
          case "north america":
            northAmericaFuelCost += country.getFuelCost();
            break;
          case "south america":
            southAmericaFuelCost += country.getFuelCost();
            break;
          case "australia":
            australiaFuelCost += country.getFuelCost();
            break;
        }
      }
    }

    Map<String, Integer> continents = new HashMap<>();

    continents.put("Asia", asiaFuelCost);
    continents.put("Africa", africaFuelCost);
    continents.put("Europe", europeFuelCost);
    continents.put("North America", northAmericaFuelCost);
    continents.put("South America", southAmericaFuelCost);
    continents.put("Australia", australiaFuelCost);

    List<String> visitedContinents = new ArrayList<>();

    for (Map.Entry<String, Integer> entry : continents.entrySet()) {
      if (entry.getValue() > 0) {
        visitedContinents.add(entry.getKey() + " (" + entry.getValue() + ")");
      }
    }

    StringBuilder continentsBuilder = displayListFormatter(visitedContinents, s -> s);

    MessageCli.CONTINENT_INFO.printMessage(continentsBuilder.toString());
  }

  public <T> StringBuilder displayListFormatter(List<T> items, Function<T, String> adapter) {
    StringBuilder sb = new StringBuilder();
    sb.append("[");
    for (T item : items) {
      sb.append(adapter.apply(item)).append(", ");
    }
    if (items.size() > 0) {
      sb.setLength(sb.length() - 2); // Remove last comma and space
    }
    sb.append("]");
    return sb;
  }
}
