package com.prosilion.nostr.curated;

import com.prosilion.nostr.EventTestFixtures;
import com.prosilion.nostr.NostrException;
import com.prosilion.nostr.event.AddressableEvent;
import com.prosilion.nostr.event.BadgeDefinitionGenericEvent;
import com.prosilion.nostr.event.BaseEvent;
import com.prosilion.nostr.event.FormulaEvent;
import com.prosilion.nostr.event.GenericEventRecord;
import com.prosilion.nostr.event.curated.BadgeDefinitionReputationEvent;
import com.prosilion.nostr.event.curated.CuratedFormulaEvent;
import com.prosilion.nostr.event.internal.Relay;
import com.prosilion.nostr.tag.AddressTag;
import com.prosilion.nostr.tag.BaseTag;
import com.prosilion.nostr.tag.ExternalIdentityTag;
import com.prosilion.nostr.tag.IdentifierTag;
import com.prosilion.nostr.tag.ReferenceTag;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BadgeDefinitionReputationEventTest extends EventTestFixtures {
  public static final Relay relay = new Relay("ws://localhost:5555");

  private final BadgeDefinitionGenericEvent badgeDefnUpvoteEvent = new BadgeDefinitionGenericEvent(upvoteDefnCreator, upvoteIdentifierTag, relay);
  private final BadgeDefinitionGenericEvent badgeDefnDownvoteEvent = new BadgeDefinitionGenericEvent(upvoteDefnCreator, downvoteIdentifierTag, relay);

  private final CuratedFormulaEvent plusOneCuratedFormulaEvent =
     new CuratedFormulaEvent(
        aImgIdentity,
        new FormulaEvent(
           formulaCreator,
           formulaPlusOneIdentifierTag,
           badgeDefnUpvoteEvent,
           PLUS_ONE_FORMULA,
           relay),
        new ReferenceTag(relayArgUrl),
        relayArgRelay);

  private final CuratedFormulaEvent minusOneCuratedFormulaEvent =
     new CuratedFormulaEvent(
        aImgIdentity,
        new FormulaEvent(
           formulaCreator,
           formulaMinusOneIdentifierTag,
           badgeDefnDownvoteEvent,
           MINUS_ONE_FORMULA,
           relay),
        new ReferenceTag(relayArgUrl),
        relayArgRelay);

  public BadgeDefinitionReputationEventTest() {
  }

  @Test
  void testValidBadgeDefinitionReputationEventWithPlusOneFormulaEvent() {
    BadgeDefinitionReputationEvent expectedBadgeDefinitionReputationEvent = new BadgeDefinitionReputationEvent(
       aImgIdentity,
       repDefnCreator.getPublicKey(),
       reputationIdentifierTag,
       EXTERNAL_IDENTITY_TAG, relay,
       plusOneCuratedFormulaEvent);

    assertEquals(plusOneCuratedFormulaEvent.getIdentifierTag(), expectedBadgeDefinitionReputationEvent.getTypeSpecificTags(AddressTag.class).getFirst().getIdentifierTag());

    BadgeDefinitionReputationEvent badgeDefinitionReputationEvent = new BadgeDefinitionReputationEvent(
       expectedBadgeDefinitionReputationEvent.getGenericEventRecord(),
       addressTag -> plusOneCuratedFormulaEvent);

    assertEquals(
       expectedBadgeDefinitionReputationEvent.getCuratedFormulaEvents(),
       badgeDefinitionReputationEvent.getCuratedFormulaEvents());
  }

  @Test
  final void testGenericEventRecordCtorIncorrectKind() {
    assertTrue(
       assertThrows(NostrException.class, () ->
          new BadgeDefinitionReputationEvent(
             plusOneCuratedFormulaEvent.asGenericEventRecord(),
             addressTag -> plusOneCuratedFormulaEvent))
          .getMessage().contains("Incorrect Kind [30006] (expected Kind: [30009])"));
  }

  @Test
  void testValidBadgeDefinitionReputationEventWithPlusOneMinusOneFormulaEvent() {
    List<CuratedFormulaEvent> formulaEvents = List.of(plusOneCuratedFormulaEvent, minusOneCuratedFormulaEvent);
    BadgeDefinitionReputationEvent expected = new BadgeDefinitionReputationEvent(
       aImgIdentity,
       repDefnCreator.getPublicKey(),
       reputationIdentifierTag,
       EXTERNAL_IDENTITY_TAG, relay,
       formulaEvents);

    BadgeDefinitionReputationEvent badgeDefinitionReputationEvent = new BadgeDefinitionReputationEvent(
       expected.getGenericEventRecord(),
       addressTag ->
          formulaEvents.stream().filter(formulaEvent ->
                addressTag.equals(formulaEvent.asAddressableEventAddressTag()))
             .findFirst().orElseThrow());

    assertEquals(
       expected.getCuratedFormulaEvents(),
       badgeDefinitionReputationEvent.getCuratedFormulaEvents());
  }

  @Test
  void testValidBadgeDefinitionReputationEventWithPlusOneMinusOneFormulaEventUsingVarArgs() {
    BadgeDefinitionReputationEvent expected = new BadgeDefinitionReputationEvent(
       aImgIdentity,
       repDefnCreator.getPublicKey(),
       reputationIdentifierTag,
       EXTERNAL_IDENTITY_TAG, relay,
       plusOneCuratedFormulaEvent, minusOneCuratedFormulaEvent);

    List<CuratedFormulaEvent> formulaEvents = List.of(plusOneCuratedFormulaEvent, minusOneCuratedFormulaEvent);
    BadgeDefinitionReputationEvent badgeDefinitionReputationEvent = new BadgeDefinitionReputationEvent(
       expected.getGenericEventRecord(),
       addressTag ->
          formulaEvents.stream().filter(formulaEvent ->
                addressTag.equals(formulaEvent.asAddressableEventAddressTag()))
             .findFirst().orElseThrow());

    assertEquals(2, expected.getCuratedFormulaEvents().size());
    assertEquals(2, badgeDefinitionReputationEvent.getCuratedFormulaEvents().size());

    assertTrue(expected.getCuratedFormulaEvents().stream().map(CuratedFormulaEvent::getContent).anyMatch("+1"::equals));
    assertTrue(expected.getCuratedFormulaEvents().stream().map(CuratedFormulaEvent::getContent).anyMatch("-1"::equals));

    assertEquals(
       expected.getCuratedFormulaEvents(),
       badgeDefinitionReputationEvent.getCuratedFormulaEvents());
  }

  @Test
  void testValidBadgeDefinitionReputationEventWithPopulatedFormulaEvents() {
    CuratedFormulaEvent minusOneCuratedFormulaEvent = new CuratedFormulaEvent(
       aImgIdentity,
       new FormulaEvent(
          formulaCreator,
          formulaMinusOneIdentifierTag,
          new BadgeDefinitionGenericEvent(
             aImgIdentity,
             downvoteIdentifierTag,
             relay),
          MINUS_ONE_FORMULA,
          relay),
       new ReferenceTag(relayArgUrl),
       relayArgRelay);

    List<CuratedFormulaEvent> plusOneMinusOneFormulaEvents = List.of(plusOneCuratedFormulaEvent, minusOneCuratedFormulaEvent);
    BadgeDefinitionReputationEvent expected = new BadgeDefinitionReputationEvent(
       aImgIdentity,
       repDefnCreator.getPublicKey(),
       reputationIdentifierTag,
       EXTERNAL_IDENTITY_TAG, relay,
       plusOneMinusOneFormulaEvents);

    List<CuratedFormulaEvent> expectedFormulaEvents = expected.getCuratedFormulaEvents();

    BadgeDefinitionReputationEvent badgeDefinitionReputationEvent = new BadgeDefinitionReputationEvent(
       expected.getGenericEventRecord(),
       addressTag ->
          Stream.of(plusOneCuratedFormulaEvent, minusOneCuratedFormulaEvent).filter(formulaEvent ->
             formulaEvent.asAddressableEventAddressTag().equals(addressTag)).findFirst().orElseThrow());

    List<CuratedFormulaEvent> actualFormulaEvents = badgeDefinitionReputationEvent.getCuratedFormulaEvents();

    assertTrue(expectedFormulaEvents.stream()
       .map(AddressableEvent::asAddressableEventAddressTag).toList()
       .containsAll(actualFormulaEvents.stream().map(AddressableEvent::asAddressableEventAddressTag).toList()));
  }

  @Test
  void testValidBadgeDefinitionReputationEvent() {
    BadgeDefinitionReputationEvent badgeDefinitionReputationEvent = new BadgeDefinitionReputationEvent(
       aImgIdentity,
       repDefnCreator.getPublicKey(),
       reputationIdentifierTag,
       EXTERNAL_IDENTITY_TAG, relay,
       plusOneCuratedFormulaEvent);

    assertEquals(EXTERNAL_IDENTITY_TAG, badgeDefinitionReputationEvent.getExternalIdentityTag());
  }

  @Test
  void testInequalityEventCopies() {
    BadgeDefinitionGenericEvent badgeDefinitionUpvoteEvent = new BadgeDefinitionGenericEvent(aImgIdentity, upvoteIdentifierTag, relay);
    CuratedFormulaEvent plusOneCuratedFormulaEvent = new CuratedFormulaEvent(
       aImgIdentity,
       new FormulaEvent(
          formulaCreator,
          formulaPlusOneIdentifierTag,
          badgeDefinitionUpvoteEvent,
          PLUS_ONE_FORMULA,
          relay),
       new ReferenceTag(relayArgUrl),
       relayArgRelay);

    assertNotEquals(
       new BadgeDefinitionReputationEvent(
          aImgIdentity,
          repDefnCreator.getPublicKey(),
          reputationIdentifierTag,
          EXTERNAL_IDENTITY_TAG, relay,
          plusOneCuratedFormulaEvent),
       new BadgeDefinitionReputationEvent(
          aImgIdentity,
          repDefnCreator.getPublicKey(),
          reputationIdentifierTag,
          EXTERNAL_IDENTITY_TAG, relay,
          plusOneCuratedFormulaEvent));

    assertNotEquals(
       new BadgeDefinitionReputationEvent(
          aImgIdentity,
          repDefnCreator.getPublicKey(),
          reputationIdentifierTag,
          EXTERNAL_IDENTITY_TAG, relay,
          plusOneCuratedFormulaEvent),
       new BadgeDefinitionReputationEvent(
          aImgIdentity,
          repDefnCreator.getPublicKey(),
          reputationIdentifierTag,
          EXTERNAL_IDENTITY_TAG, relay,
          new CuratedFormulaEvent(
             aImgIdentity,
             new FormulaEvent(
                formulaCreator,
                formulaPlusOneIdentifierTag,
                badgeDefinitionUpvoteEvent,
                PLUS_ONE_FORMULA,
                relay),
             new ReferenceTag(relayArgUrl),
             relayArgRelay)));
  }

  @Test
  void testInequality() {
    BadgeDefinitionGenericEvent badgeDefinitionUpvoteEvent = new BadgeDefinitionGenericEvent(aImgIdentity, upvoteIdentifierTag, relay);
    CuratedFormulaEvent plusOneCuratedFormulaEvent =
       new CuratedFormulaEvent(
          aImgIdentity,
          new FormulaEvent(
             formulaCreator,
             formulaPlusOneIdentifierTag,
             badgeDefinitionUpvoteEvent,
             PLUS_ONE_FORMULA,
             relay),
          new ReferenceTag(relayArgUrl),
          relayArgRelay);

    assertNotEquals(
       new BadgeDefinitionReputationEvent(
          aImgIdentity,
          repDefnCreator.getPublicKey(),
          reputationIdentifierTag,
          EXTERNAL_IDENTITY_TAG, relay,
          plusOneCuratedFormulaEvent),
       new BadgeDefinitionReputationEvent(
          aImgIdentity,
          repDefnCreator.getPublicKey(),
          new IdentifierTag("DIFFERENT_REPUTATION"),
          EXTERNAL_IDENTITY_TAG, relay,
          plusOneCuratedFormulaEvent));

    assertNotEquals(
       new BadgeDefinitionReputationEvent(
          aImgIdentity,
          repDefnCreator.getPublicKey(),
          reputationIdentifierTag,
          EXTERNAL_IDENTITY_TAG, relay,
          plusOneCuratedFormulaEvent),
       new BadgeDefinitionReputationEvent(
          aImgIdentity,
          repDefnCreator.getPublicKey(),
          reputationIdentifierTag,
          EXTERNAL_IDENTITY_TAG, relay,
          new CuratedFormulaEvent(
             aImgIdentity,
             new FormulaEvent(
                formulaCreator,
                formulaPlusOneIdentifierTag,
                badgeDefinitionUpvoteEvent,
                "+2",
                relay),
             new ReferenceTag(relayArgUrl),
             relayArgRelay)));

    assertNotEquals(
       new BadgeDefinitionReputationEvent(
          aImgIdentity,
          repDefnCreator.getPublicKey(),
          reputationIdentifierTag,
          EXTERNAL_IDENTITY_TAG, relay,
          plusOneCuratedFormulaEvent),
       plusOneCuratedFormulaEvent);

    assertNotEquals(badgeDefinitionUpvoteEvent, plusOneCuratedFormulaEvent);
  }

  @Test
  void uniqueIdentifierTags() {
    BadgeDefinitionGenericEvent badgeDefinitionUpvoteEvent = new BadgeDefinitionGenericEvent(aImgIdentity, upvoteIdentifierTag, relay);
    CuratedFormulaEvent plusOneCuratedFormulaEvent =
       new CuratedFormulaEvent(aImgIdentity,
          new FormulaEvent(
             formulaCreator,
             formulaPlusOneIdentifierTag,
             badgeDefinitionUpvoteEvent,
             PLUS_ONE_FORMULA,
             relay),
          new ReferenceTag(relayArgUrl),
          relayArgRelay);
    List<BaseTag> baseTags = new ArrayList<>();
    baseTags.add(new IdentifierTag("DIFFERENT_REPUTATION"));
    BadgeDefinitionReputationEvent badgeDefinitionReputationEvent = new BadgeDefinitionReputationEvent(
       aImgIdentity,
       upvoteDefnCreator.getPublicKey(),
       reputationIdentifierTag,
       EXTERNAL_IDENTITY_TAG, baseTags, relay, List.of(plusOneCuratedFormulaEvent));

    assertEquals(1, badgeDefinitionReputationEvent.getTypeSpecificTags(IdentifierTag.class).size());

    List<GenericEventRecord> externalIdentityTagList = Stream.of(badgeDefinitionUpvoteEvent, badgeDefinitionReputationEvent)
       .map(BadgeDefinitionGenericEvent::asGenericEventRecord)
       .filter(ger ->
          ger.getTypeSpecificTags(ExternalIdentityTag.class).stream()
             .toList().contains(EXTERNAL_IDENTITY_TAG))
       .toList();

    assertEquals(1, externalIdentityTagList.size());
    assertEquals(externalIdentityTagList.getFirst().asGenericEventRecord(), badgeDefinitionReputationEvent.asGenericEventRecord());

    List<GenericEventRecord> notExternalIdentityTagList = Stream.of(badgeDefinitionUpvoteEvent, badgeDefinitionReputationEvent)
       .map(BadgeDefinitionGenericEvent::asGenericEventRecord)
       .filter(ger ->
          !ger.getTypeSpecificTags(ExternalIdentityTag.class).stream()
             .toList().contains(EXTERNAL_IDENTITY_TAG))
       .toList();

    assertEquals(1, notExternalIdentityTagList.size());
    assertEquals(notExternalIdentityTagList.getFirst().asGenericEventRecord(), badgeDefinitionUpvoteEvent.asGenericEventRecord());
  }

  @Test
  void multipleUniqueIdentifierTags() {
    BadgeDefinitionGenericEvent badgeDefinitionUpvoteEvent = new BadgeDefinitionGenericEvent(aImgIdentity, upvoteIdentifierTag, relay);
    BadgeDefinitionGenericEvent badgeDefinitionDownvoteEvent = new BadgeDefinitionGenericEvent(aImgIdentity, downvoteIdentifierTag, relay);

    CuratedFormulaEvent plusOneCuratedFormulaEvent =
       new CuratedFormulaEvent(aImgIdentity,
          new FormulaEvent(
             formulaCreator,
             formulaPlusOneIdentifierTag,
             badgeDefinitionUpvoteEvent,
             PLUS_ONE_FORMULA,
             relay),
          new ReferenceTag(relayArgUrl),
          relayArgRelay);
    CuratedFormulaEvent minusOneCuratedFormulaEvent =
       new CuratedFormulaEvent(aImgIdentity,
          new FormulaEvent(
             formulaCreator,
             formulaMinusOneIdentifierTag,
             badgeDefinitionDownvoteEvent,
             MINUS_ONE_FORMULA,
             relay),
          new ReferenceTag(relayArgUrl),
          relayArgRelay);

    List<BaseTag> baseTags = new ArrayList<>();
    baseTags.add(new IdentifierTag("DIFFERENT_REPUTATION"));
    BadgeDefinitionReputationEvent badgeDefinitionReputationEvent = new BadgeDefinitionReputationEvent(
       aImgIdentity,
       upvoteDefnCreator.getPublicKey(),
       reputationIdentifierTag,
       EXTERNAL_IDENTITY_TAG, baseTags, relay, List.of(plusOneCuratedFormulaEvent, minusOneCuratedFormulaEvent)
    );
  }

  @Test
  void nonEmptyFormulaEventList() {
    assertTrue(
       assertThrows(
          NostrException.class, () -> new BadgeDefinitionReputationEvent(
             aImgIdentity,
             upvoteDefnCreator.getPublicKey(),
             reputationIdentifierTag,
             EXTERNAL_IDENTITY_TAG, List.of(new IdentifierTag("DIFFERENT_REPUTATION")), relay, List.of()
          )
       ).getMessage().contains(BadgeDefinitionReputationEvent.MISSING_FORMULA_EVENTS));
  }

  @Test
  void testDuplicateFormulaEventIdentifierTagsThrowsException() {
    CuratedFormulaEvent duplicatePlusOneCuratedFormulaEvent =
       new CuratedFormulaEvent(
          aImgIdentity,
          new FormulaEvent(
             formulaCreator,
             formulaPlusOneIdentifierTag,
             badgeDefnUpvoteEvent,
             "+2",
             relay),
          new ReferenceTag(relayArgUrl),
          relayArgRelay);

    assertTrue(
       assertThrows(
          NostrException.class, () ->
             new BadgeDefinitionReputationEvent(
                aImgIdentity,
                upvoteDefnCreator.getPublicKey(),
                reputationIdentifierTag,
                EXTERNAL_IDENTITY_TAG, relay,
                List.of(plusOneCuratedFormulaEvent, duplicatePlusOneCuratedFormulaEvent))).getMessage().contains(
          BadgeDefinitionReputationEvent.MATCHING_IDENTIFIER_TAGS_FOUND));
  }

  @Test
  void testDifferentFormulaUuidsWithDuplicateFormulaContentsDoNotThrowException() {
    BadgeDefinitionReputationEvent event = new BadgeDefinitionReputationEvent(
       aImgIdentity, upvoteDefnCreator.getPublicKey(), reputationIdentifierTag, EXTERNAL_IDENTITY_TAG, relay,
       List.of(
          new CuratedFormulaEvent(
             aImgIdentity,
             new FormulaEvent(
                formulaCreator,
                formulaPlusOneIdentifierTag,
                new BadgeDefinitionGenericEvent(
                   aImgIdentity,
                   upvoteIdentifierTag,
                   relay),
                PLUS_ONE_FORMULA,
                relay),
             new ReferenceTag(relayArgUrl),
             relayArgRelay),
          new CuratedFormulaEvent(
             aImgIdentity,
             new FormulaEvent(
                formulaCreator,
                new IdentifierTag(FORMULA_PLUS_ONE + "_AGAIN"),
                new BadgeDefinitionGenericEvent(
                   aImgIdentity,
                   new IdentifierTag(AWARD_UNIT_UPVOTE + "_AGAIN"),
                   relay),
                PLUS_ONE_FORMULA,
                relay),
             new ReferenceTag(relayArgUrl),
             relayArgRelay)));

    assertEquals(2, event.getCuratedFormulaEvents().size());
    assertTrue(event.getCuratedFormulaEvents().stream().map(BaseEvent::getContent).allMatch("+1"::equals));
  }

  @Test
  void testAddressTagCount() {
    BadgeDefinitionReputationEvent expected = new BadgeDefinitionReputationEvent(
       aImgIdentity,
       repDefnCreator.getPublicKey(),
       reputationIdentifierTag,
       EXTERNAL_IDENTITY_TAG, relay,
       plusOneCuratedFormulaEvent);

    assertEquals(1, expected.getCuratedFormulaEvents().size());
  }

  @Test
  void testGetTypeSpecificTags() {
    assertEquals(1,
       new BadgeDefinitionGenericEvent(
          aImgIdentity,
          reputationIdentifierTag, relay).getTypeSpecificTags(IdentifierTag.class).size());
  }
}
