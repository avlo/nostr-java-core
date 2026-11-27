package com.prosilion.nostr.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.time.temporal.ValueRange;
import lombok.Getter;

@Getter
public enum Kind {
  SET_METADATA(0, "set_metadata"),
  TEXT_NOTE(1, "text_note"),
  RECOMMEND_SERVER(2, "recommend_server"),
  FOLLOW_LIST(3, "follow_list"),
  ENCRYPTED_DIRECT_MESSAGE(4, "encrypted_direct_message"),
  DELETION(5, "deletion"),
  REPOST(6, "repost"),
  REACTION(7, "reaction"),
  BADGE_AWARD_EVENT(8, "badge_award_event"),
  CHANNEL_CREATE(40, "channel_create"),
  CHANNEL_METADATA(41, "channel_metadata"),
  CHANNEL_MESSAGE(42, "channel_message"),
  HIDE_MESSAGE(43, "hide_message"),
  MUTE_USER(44, "mute_user"),
  ENCRYPTED_PAYLOADS(44, "encrypted_payloads"),
  OTS_EVENT(1040, "ots_event"),
  RESERVED_CASHU_WALLET_TOKENS(7_374, "reserved_cashu_wallet_tokens"),
  WALLET_UNSPENT_PROOF(7_375, "wallet_unspent_proof"),
  WALLET_TX_HISTORY(7_376, "wallet_tx_history"),
  ZAP_REQUEST(9734, "zap_request"),
  ZAP_RECEIPT(9735, "zap_receipt"),
  MUTE_LIST(10_000, "mute_list"),
  PIN_LIST(10_001, "pin_list"),
  RELAY_LIST_METADATA(10_002, "relay_list_metadata"),
  BLOCKED_RELAYS_LIST(10_006, "blocked_relays_list"),
  SEARCH_RELAYS_LIST(10_007, "search_relays_list"),
  BADGE_PROFILE_EVENT(10_008, "badge_profile_event"),
  EPHEMERAL_EVENT(20_000, "ephemeral_event"),
  CLIENT_AUTH(22_242, "authentication_of_clients_to_relays"),
  STALL_CREATE_OR_UPDATE(30_017, "create_or_update_stall"),
  PRODUCT_CREATE_OR_UPDATE(30_018, "create_or_update_product"),
  PRE_LONG_FORM_CONTENT(30_023, "long_form_content"),
  FOLLOW_SETS(30_000, "follow_sets"),
  RELAY_SETS(30_002, "relay_sets"),
  CURATION_SETS_BADGE_AWARD_EVENT(30_004, "curation_sets_badge_award_event"),
  CURATION_SETS_BADGE_DEFINITION_EVENT(30_005, "curation_sets_badge_definition_event"),
  CURATION_SETS_FORMULA_EVENT(30_006, "curation_sets_formula_event"),
  BADGE_SETS_EVENT(30_008, "badge_sets_event"),
  BADGE_DEFINITION_EVENT(30_009, "badge_definition_event"),
  ARBITRARY_CUSTOM_APP_DATA(30_078, "arbitrary_custom_app_data"),
  RELAY_DISCOVERY(30_166, "relay_discovery"),
  CLASSIFIED_LISTING_ACTIVE(30_402, "classified_listing_active"),
  CLASSIFIED_LISTING_INACTIVE(30_403, "classified_listing_inactive"),
  CLASSIFIED_LISTING_DRAFT(30_403, "classified_listing_draft"),
  CALENDAR_DATE_BASED_EVENT(31_922, "calendar_date_based_event"),
  CALENDAR_TIME_BASED_EVENT(31_923, "calendar_time_based_event"),
  CALENDAR_RSVP_EVENT(31_925, "calendar_rsvp_event"),  
  WALLET(37_375, "wallet"),
  GROUP_ADMINS(39_001, "relay_based_groups_admins"),
  GROUP_MEMBERS(39_002, "relay_based_groups_members");

  @JsonValue
  private final int value;

  private final String name;

  Kind(int i, String name) {
    this.value = i;
    this.name = name;
  }

  @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
  public static Kind valueOf(int value) {
    if (!ValueRange.of(0, 65_535).isValidIntValue(value)) {
      throw new IllegalArgumentException(String.format("Kind [%d] must be between 0 and 65535", value));
    }
    for (Kind k : values()) {
      if (k.getValue() == value) {
        return k;
      }
    }

    return TEXT_NOTE;
  }

  @Override
  public String toString() {
    return Integer.toString(value);
  }
}
