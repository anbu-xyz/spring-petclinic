package uk.anbu.spring.sample.petclinic.ui;

import java.util.List;

/**
 * A navigation bar entry; {@code text} is a message code.
 */
public record MenuBarItem(String link, String active, String title, String glyph, String text) {
	public static final List<MenuBarItem> MENU_ITEMS = List.of(
		new MenuBarItem("/", "home", "home page", "home", "home"),
		new MenuBarItem("/owners/find", "owners", "find owners", "search", "findOwners"),
		new MenuBarItem("/vets.html", "vets", "veterinarians", "th-list", "vets"),
		new MenuBarItem("/oups", "error", "trigger a RuntimeException to see how it is handled", "exclamation-triangle", "error")
	);
}
