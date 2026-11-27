package com.prosilion.nostr;

import com.prosilion.nostr.event.SearchRelaysListEvent;
import com.prosilion.nostr.event.internal.Relay;
import com.prosilion.nostr.tag.RelaysTag;
import com.prosilion.nostr.user.Identity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

public class SearchRelaysListEventTest extends EventTestFixtures {
  public static final Relay auxRelay = new Relay("ws://localhost:5555");
  public static final Relay auxRelay2 = new Relay("ws://localhost:5556");
  public static final Relay auxRelayDuplicate = new Relay("ws://localhost:5555");
  public static final Identity authorIdentity = Identity.generateRandomIdentity();

  @Test
  final void testConstructor() {
    SearchRelaysListEvent searchRelaysListEvent = new SearchRelaysListEvent(authorIdentity, new RelaysTag(auxRelay));
    assertEquals(searchRelaysListEvent, new SearchRelaysListEvent(searchRelaysListEvent.asGenericEventRecord()));
  }

  @Test
  final void testMultipleRelaysConstructor() {
    SearchRelaysListEvent searchRelaysListEvent = new SearchRelaysListEvent(
       authorIdentity, new RelaysTag(auxRelay, auxRelay2));
    assertEquals(searchRelaysListEvent, new SearchRelaysListEvent(searchRelaysListEvent.asGenericEventRecord()));
  }

  @Test
  final void testMultipleRelaysWithDuplicateConstructor() {
    assertThrows(IllegalArgumentException.class, () -> new SearchRelaysListEvent(
       authorIdentity, new RelaysTag(auxRelay, auxRelay2, auxRelay)));
  }

  @Test
  final void testMultipleRelaysWithDuplicateRelayUrlConstructor() {
    assertThrows(IllegalArgumentException.class, () -> new SearchRelaysListEvent(
       authorIdentity, new RelaysTag(auxRelay, auxRelay2, auxRelayDuplicate)));
  }
}

