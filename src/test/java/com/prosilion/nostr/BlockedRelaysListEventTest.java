package com.prosilion.nostr;

import com.prosilion.nostr.event.BlockedRelaysListEvent;
import com.prosilion.nostr.event.internal.Relay;
import com.prosilion.nostr.tag.RelaysTag;
import com.prosilion.nostr.user.Identity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

public class BlockedRelaysListEventTest extends EventTestFixtures {
  public static final Relay auxRelay = new Relay("ws://localhost:5555");
  public static final Relay auxRelay2 = new Relay("ws://localhost:5556");
  public static final Relay auxRelayDuplicate = new Relay("ws://localhost:5555");
  public static final Identity authorIdentity = Identity.generateRandomIdentity();

  @Test
  final void testConstructor() {
    BlockedRelaysListEvent blockedRelaysListEvent = new BlockedRelaysListEvent(authorIdentity, new RelaysTag(auxRelay), "");
    assertEquals(blockedRelaysListEvent, new BlockedRelaysListEvent(blockedRelaysListEvent.asGenericEventRecord()));
  }

  @Test
  final void testMultipleRelaysConstructor() {
    BlockedRelaysListEvent blockedRelaysListEvent = new BlockedRelaysListEvent(
       authorIdentity, new RelaysTag(auxRelay, auxRelay2), "");
    assertEquals(blockedRelaysListEvent, new BlockedRelaysListEvent(blockedRelaysListEvent.asGenericEventRecord()));
  }

  @Test
  final void testMultipleRelaysWithDuplicateConstructor() {
    assertThrows(IllegalArgumentException.class, () -> new BlockedRelaysListEvent(
       authorIdentity, new RelaysTag(auxRelay, auxRelay2, auxRelay), ""));
  }

  @Test
  final void testMultipleRelaysWithDuplicateRelayUrlConstructor() {
    assertThrows(IllegalArgumentException.class, () -> new BlockedRelaysListEvent(
       authorIdentity, new RelaysTag(auxRelay, auxRelay2, auxRelayDuplicate)));
  }
}

