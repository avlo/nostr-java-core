package com.prosilion.nostr.curated;

import com.prosilion.nostr.EventTestFixtures;
import com.prosilion.nostr.event.BadgeAwardCanonicalEvent;
import com.prosilion.nostr.event.BadgeDefinitionGenericEvent;
import com.prosilion.nostr.event.FormulaEvent;
import com.prosilion.nostr.event.curated.BadgeAwardReputationEvent;
import com.prosilion.nostr.event.curated.BadgeDefinitionReputationEvent;
import com.prosilion.nostr.event.curated.CuratedBadgeAwardCanonicalEvent;
import com.prosilion.nostr.event.curated.CuratedFormulaEvent;
import com.prosilion.nostr.tag.AddressTag;
import com.prosilion.nostr.tag.ExternalIdentityTag;
import com.prosilion.nostr.tag.IdentifierTag;
import com.prosilion.nostr.tag.PubKeyTag;
import com.prosilion.nostr.tag.ReferenceTag;
import com.prosilion.nostr.tag.RelayTag;
import com.prosilion.nostr.user.Identity;
import com.prosilion.nostr.user.PublicKey;
import lombok.NonNull;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BadgeAwardReputationEventTest extends EventTestFixtures {
  private final BadgeDefinitionGenericEvent badgeDefnUpvoteEvent =
     new BadgeDefinitionGenericEvent(aImgIdentity, upvoteIdentifierTag, relayArgRelay);

  public static final String PLATFORM = BadgeAwardReputationEventTest.class.getPackageName();
  public static final String IDENTITY = BadgeAwardReputationEventTest.class.getSimpleName();
  public static final String PROOF = String.valueOf(BadgeAwardReputationEventTest.class.hashCode());

  private final CuratedFormulaEvent plusOneCuratedFormulaEvent =
     new CuratedFormulaEvent(
        aImgIdentity,
        new FormulaEvent(
           formulaCreator,
           formulaPlusOneIdentifierTag,
           defnEvent_YesYes_Upvote,
           PLUS_ONE_FORMULA,
           relayArgRelay),
        new ReferenceTag(relayArgUrl),
        relayArgRelay);
  private final ExternalIdentityTag externalIdentityTag = new ExternalIdentityTag(PLATFORM, IDENTITY, PROOF);

  PublicKey badgeReceiverPublicKey = Identity.generateRandomIdentity().getPublicKey();

  BadgeDefinitionReputationEvent badgeDefinitionReputationEvent;

  public BadgeAwardReputationEventTest() {
    this.badgeDefinitionReputationEvent = new BadgeDefinitionReputationEvent(
       aImgIdentity,
       repDefnCreator.getPublicKey(),
       reputationIdentifierTag,
       externalIdentityTag, relay,
       plusOneCuratedFormulaEvent);
  }

  @Test
  void testValidBadgeAwardReputationEvent() {
    BadgeAwardReputationEvent expected = new BadgeAwardReputationEvent(
       aImgIdentity,
       badgeReceiverPublicKey,
       externalIdentityTag, badgeDefinitionReputationEvent, BigDecimal.ZERO, relay
    );

    BadgeAwardReputationEvent badgeAwardReputationEvent = new BadgeAwardReputationEvent(
       expected.getGenericEventRecord(),
       addressTag -> badgeDefinitionReputationEvent);

    assertEquals(expected, badgeAwardReputationEvent);
    assertEquals(expected.getBadgeDefinitionEvent(), badgeAwardReputationEvent.getBadgeDefinitionEvent());
    assertEquals(List.of(expected.getAddressableEvent().asAddressableEventAddressTag()), List.of(badgeAwardReputationEvent.getAddressableEvent().asAddressableEventAddressTag()));
    assertEquals(expected.getExternalIdentityTag(), badgeAwardReputationEvent.getExternalIdentityTag());
    assertEquals(expected.getRelayTag(), badgeAwardReputationEvent.getRelayTag());
  }

  @Test
  void testPostHashIdentifierEquality() {
    BadgeAwardCanonicalEvent badgeAwardUpvoteEvent =
       new BadgeAwardCanonicalEvent(
          submitter,
          recipient.getPublicKey(),
          defnEvent_YesYes_Upvote,
          List.of(baseTagsRelayTag),
          relayArgRelay);

    CuratedBadgeAwardCanonicalEvent curatedBadgeAwardUpvoteEvent = new CuratedBadgeAwardCanonicalEvent(
       aImgIdentity,
       badgeAwardUpvoteEvent,
       new ReferenceTag(relayArgUrl),
       new ReferenceTag(relayArgUrl),
       relayArgRelay);

    assertTrue(contains(List.of(curatedBadgeAwardUpvoteEvent), plusOneCuratedFormulaEvent));
  }

  private boolean contains(@NonNull List<CuratedBadgeAwardCanonicalEvent> curatedBadgeAwardCanonicalEventList, CuratedFormulaEvent curatedFormulaEvent) {
    return curatedBadgeAwardCanonicalEventList.stream()
       .map(curatedBadgeAwardCanonicalEvent ->
          String.valueOf(
             Objects.hash(
                curatedBadgeAwardCanonicalEvent.getAddressTag().getIdentifierTag().getUuid(),
                curatedFormulaEvent.getAddressTag().getIdentifierTag().getUuid())))
       .toList().contains(curatedFormulaEvent.getIdentifierTag().getUuid());
  }

  @Test
  void plusTenTest() {
    String AWARD_UNIT_TEN_VOTE = "BDG_DEF_UNIT_TEN_UP";
    IdentifierTag tenVoteIdentifierTag = new IdentifierTag(AWARD_UNIT_TEN_VOTE);
    BadgeDefinitionGenericEvent defnEvent_TenVote = new BadgeDefinitionGenericEvent(upvoteDefnCreator, tenVoteIdentifierTag, List.of(baseTagsRelayTag), "", relayArgRelay);

    BadgeAwardCanonicalEvent badgeAwardTenVoteEvent =
       new BadgeAwardCanonicalEvent(
          submitter,
          recipient.getPublicKey(),
          defnEvent_TenVote,
          List.of(baseTagsRelayTag),
          relayArgRelay);

    CuratedBadgeAwardCanonicalEvent curatedBadgeAwardTenVoteEvent = new CuratedBadgeAwardCanonicalEvent(
       aImgIdentity,
       badgeAwardTenVoteEvent,
       new ReferenceTag(relayArgUrl),
       new ReferenceTag(relayArgUrl),
       relayArgRelay);

    String PLUS_TEN_FORMULA = "+10";
    CuratedFormulaEvent plusTenCuratedFormulaEvent =
       new CuratedFormulaEvent(
          aImgIdentity,
          new FormulaEvent(
             formulaCreator,
             tenVoteIdentifierTag,
             badgeDefnUpvoteEvent,
             PLUS_TEN_FORMULA, relay),
          new ReferenceTag(relayArgUrl),
          relayArgRelay);

    contains(List.of(curatedBadgeAwardTenVoteEvent), plusTenCuratedFormulaEvent);
  }

  @Test
  void testSingularAddressTag() {
    BadgeAwardReputationEvent badgeAwardReputationEvent = new BadgeAwardReputationEvent(
       repDefnCreator,
       badgeReceiverPublicKey,
       externalIdentityTag, badgeDefinitionReputationEvent, List.of(badgeDefinitionReputationEvent.asAddressableEventAddressTag()), BigDecimal.ZERO, relay
    );

    assertEquals(1, List.of(badgeAwardReputationEvent.getAddressableEvent().asAddressableEventAddressTag()).size());
    assertEquals(1, badgeAwardReputationEvent.getTypeSpecificTags(AddressTag.class).size());
    assertEquals(1, badgeAwardReputationEvent.getTypeSpecificTags(ExternalIdentityTag.class).size());
    assertEquals(1, badgeAwardReputationEvent.getBadgeDefinitionEvent().getTypeSpecificTags(IdentifierTag.class).size());

    assertEquals(1, badgeAwardReputationEvent.getTypeSpecificTags(PubKeyTag.class).size());
    assertEquals(1, badgeAwardReputationEvent.getTypeSpecificTags(RelayTag.class).size());
  }
}
