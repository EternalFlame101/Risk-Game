package nz.ac.auckland.se281;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;

/** This class is the main entry point. */
public class MapEngine {
  /** Custom exception to indicate that a country name is invalid. */
  public class InvalidCountryNameException extends RuntimeException {
    public InvalidCountryNameException(String countryName) {
      super(countryName);
    }
  }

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
      } catch (InvalidCountryNameException e) {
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
      } catch (InvalidCountryNameException e) {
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
      } catch (InvalidCountryNameException e) {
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
    Map<String, Integer> continents = new LinkedHashMap<>();

    for (Country country : route) {
      String continent = country.getContinent();

      // Skip fuel cost for start and end countries
      if (!country.equals(startCountry) && !country.equals(endCountry)) {
        if (!continents.containsKey(continent)) {
          continents.put(continent, 0);
        }
        continents.put(continent, continents.get(continent) + country.getFuelCost());
      } else {
        // Ensure start and end continent are in map (if not already)
        if (!continents.containsKey(continent)) {
          continents.put(continent, 0);
        }
      }
    }

    List<String> visitedContinents = new ArrayList<>();

    int totalFuelCost = 0;
    int maxFuelCost = 0;
    String maxFuelContinent = "";

    // Format the visited continents with their fuel costs
    for (Map.Entry<String, Integer> entry : continents.entrySet()) {
      visitedContinents.add(entry.getKey() + " (" + entry.getValue() + ")");
      totalFuelCost += entry.getValue();

      // Check for the continent with the maximum fuel cost
      // If the current continent's fuel cost is greater than the max, update it
      if (entry.getValue() > maxFuelCost) {
        maxFuelCost = entry.getValue();
        maxFuelContinent = entry.getKey() + " (" + entry.getValue() + ")";
      }
    }

    StringBuilder continentsBuilder = displayListFormatter(visitedContinents, s -> s);

    if (maxFuelContinent.isEmpty()) {
      // Take the first continent from continentsBuilder if no fuel cost was recorded
      maxFuelContinent = continentsBuilder.substring(1, continentsBuilder.indexOf("]"));
    }

    MessageCli.CONTINENT_INFO.printMessage(continentsBuilder.toString());

    MessageCli.FUEL_INFO.printMessage(String.valueOf(totalFuelCost));

    MessageCli.FUEL_CONTINENT_INFO.printMessage(maxFuelContinent);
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

  /**
   * Validates the country name by checking if it exists in the graph.
   *
   * @param countryName The name of the country to validate
   * @return The Country object if the name is valid
   * @throws InvalidCountryNameException (Custom Execption) If the country name is invalid
   */
  public Country validateCountryName(String countryName) {
    Country country = mapGraph.getCountryByName(countryName);
    if (country == null) {
      throw new InvalidCountryNameException(
          countryName); // Throw exception if the country is invalid
    }
    return country; // Return the valid Country object
  }
}
