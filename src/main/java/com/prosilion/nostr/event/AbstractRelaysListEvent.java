package com.prosilion.nostr.event;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.prosilion.nostr.NostrException;
import com.prosilion.nostr.enums.Kind;
import com.prosilion.nostr.tag.BaseTag;
import com.prosilion.nostr.tag.RelaysTag;
import com.prosilion.nostr.user.Identity;
import lombok.NonNull;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

public abstract class AbstractRelaysListEvent extends ReplaceableEvent {

  public AbstractRelaysListEvent(@NonNull Identity identity, @NonNull Kind kind, @NonNull RelaysTag relaysTags, @NonNull String content) throws NostrException {
    this(identity, kind, relaysTags, List.of(), content);
  }

  public AbstractRelaysListEvent(@NonNull Identity identity, @NonNull Kind kind, @NonNull RelaysTag relaysTags, @NonNull List<BaseTag> baseTags, @NonNull String content) throws NostrException {
    super(
       identity,
       kind,
       Stream.concat(
          Stream.of(relaysTags),
          baseTags.stream().filter(Predicate.not(RelaysTag.class::isInstance))),
       content);
  }

  public AbstractRelaysListEvent(@NonNull GenericEventRecord genericEventRecord) {
    super(genericEventRecord);
  }

  @JsonIgnore
  final public RelaysTag getRelaysTag() {
    return requireFirstTag(RelaysTag.class);
  }
}
