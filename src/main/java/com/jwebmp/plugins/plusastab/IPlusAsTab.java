package com.jwebmp.plugins.plusastab;

/**
 * The configuration of the Plus As Tab client behaviour: the key that is turned into a tab.
 *
 * @param <J>
 * 		Always this type
 * @author GedMarc
 * @since 07 Feb 2017
 */
public interface IPlusAsTab<J extends IPlusAsTab<J>> {

    /**
     * Returns the key code that behaves like the tab key.
     *
     * @return the key code, null when the default (13, enter) applies
     */
    Integer getKey();

    /**
     * Sets the key code that behaves like the tab key, for example 13 for enter or 107 for the numpad plus.
     *
     * @param key
     * 		the {@code KeyboardEvent.which} key code, null for the default (13)
     *
     * @return Always this object
     */
    J setKey(Integer key);
}
