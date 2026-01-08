package movieticketing.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Theater {
    private final String theaterId;
    private final String name;
    private final Address address;
    private final List<Screen> screens;

    public Theater(String theaterId, String name, Address address) {
        this.theaterId = theaterId;
        this.name = name;
        this.address = address;
        this.screens = new ArrayList<>();
    }

    public void addScreen(Screen screen) {
        screens.add(screen);
    }

    public Screen getScreenById(String screenId) {
        return screens.stream()
                .filter(s -> s.getScreenId().equals(screenId))
                .findFirst()
                .orElse(null);
    }

    // Getters
    public String getTheaterId() { return theaterId; }
    public String getName() { return name; }
    public Address getAddress() { return address; }
    public List<Screen> getScreens() { return Collections.unmodifiableList(screens); }

    @Override
    public String toString() {
        return name + " - " + address.getCity();
    }
}
