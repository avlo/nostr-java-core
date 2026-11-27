package com.prosilion.nostr.event;

import com.prosilion.nostr.NostrException;
import com.prosilion.nostr.enums.Kind;
import com.prosilion.nostr.tag.BaseTag;
import com.prosilion.nostr.tag.RelaysTag;
import com.prosilion.nostr.user.Identity;
import lombok.NonNull;

import java.util.List;

public class BlockedRelaysListEvent extends AbstractRelaysListEvent {
  public static final String DEFAULT_CONTENT = "BlockedRelaysListEvent";

  public BlockedRelaysListEvent(@NonNull Identity identity, @NonNull RelaysTag relaysTags) throws NostrException {
    this(identity, relaysTags, List.of(), DEFAULT_CONTENT);
  }

  public BlockedRelaysListEvent(@NonNull Identity identity, @NonNull RelaysTag relaysTags, @NonNull String content) throws NostrException {
    this(identity, relaysTags, List.of(), content);
  }

  public BlockedRelaysListEvent(@NonNull Identity identity, @NonNull RelaysTag relaysTags, @NonNull List<BaseTag> baseTags, @NonNull String content) throws NostrException {
    super(identity, Kind.BLOCKED_RELAYS_LIST, relaysTags, baseTags, content);
  }

  public BlockedRelaysListEvent(@NonNull GenericEventRecord genericEventRecord) {
    super(genericEventRecord);
  }
}
