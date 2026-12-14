/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.ads.googleads.v26.resources;

import com.google.api.pathtemplate.PathTemplate;
import com.google.api.resourcenames.ResourceName;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
@NullMarked
@Generated("by gapic-generator-java")
public class PartnerMatchUserListViewName implements ResourceName {
  private static final PathTemplate CUSTOMER_ID_USER_LIST_ID_PARTNER_CUSTOMER_ID =
      PathTemplate.createWithoutUrlEncoding(
          "customers/{customer_id}/partnerMatchUserListViews/{user_list_id}~{partner_customer_id}");
  private volatile Map<String, String> fieldValuesMap;
  private final String customerId;
  private final String userListId;
  private final String partnerCustomerId;

  @Deprecated
  protected PartnerMatchUserListViewName() {
    customerId = null;
    userListId = null;
    partnerCustomerId = null;
  }

  private PartnerMatchUserListViewName(Builder builder) {
    customerId = Preconditions.checkNotNull(builder.getCustomerId());
    userListId = Preconditions.checkNotNull(builder.getUserListId());
    partnerCustomerId = Preconditions.checkNotNull(builder.getPartnerCustomerId());
  }

  public String getCustomerId() {
    return customerId;
  }

  public String getUserListId() {
    return userListId;
  }

  public String getPartnerCustomerId() {
    return partnerCustomerId;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return new Builder(this);
  }

  public static PartnerMatchUserListViewName of(
      String customerId, String userListId, String partnerCustomerId) {
    return newBuilder()
        .setCustomerId(customerId)
        .setUserListId(userListId)
        .setPartnerCustomerId(partnerCustomerId)
        .build();
  }

  public static String format(String customerId, String userListId, String partnerCustomerId) {
    return newBuilder()
        .setCustomerId(customerId)
        .setUserListId(userListId)
        .setPartnerCustomerId(partnerCustomerId)
        .build()
        .toString();
  }

  public static @Nullable PartnerMatchUserListViewName parse(String formattedString) {
    if (formattedString.isEmpty()) {
      return null;
    }
    Map<String, String> matchMap =
        CUSTOMER_ID_USER_LIST_ID_PARTNER_CUSTOMER_ID.validatedMatch(
            formattedString,
            "PartnerMatchUserListViewName.parse: formattedString not in valid format");
    return of(
        matchMap.get("customer_id"),
        matchMap.get("user_list_id"),
        matchMap.get("partner_customer_id"));
  }

  public static List<PartnerMatchUserListViewName> parseList(List<String> formattedStrings) {
    List<PartnerMatchUserListViewName> list = new ArrayList<>(formattedStrings.size());
    for (String formattedString : formattedStrings) {
      list.add(parse(formattedString));
    }
    return list;
  }

  public static List<String> toStringList(List<@Nullable PartnerMatchUserListViewName> values) {
    List<String> list = new ArrayList<>(values.size());
    for (PartnerMatchUserListViewName value : values) {
      if (value == null) {
        list.add("");
      } else {
        list.add(value.toString());
      }
    }
    return list;
  }

  public static boolean isParsableFrom(String formattedString) {
    return CUSTOMER_ID_USER_LIST_ID_PARTNER_CUSTOMER_ID.matches(formattedString);
  }

  @Override
  public Map<String, String> getFieldValuesMap() {
    if (fieldValuesMap == null) {
      synchronized (this) {
        if (fieldValuesMap == null) {
          ImmutableMap.Builder<String, String> fieldMapBuilder = ImmutableMap.builder();
          if (customerId != null) {
            fieldMapBuilder.put("customer_id", customerId);
          }
          if (userListId != null) {
            fieldMapBuilder.put("user_list_id", userListId);
          }
          if (partnerCustomerId != null) {
            fieldMapBuilder.put("partner_customer_id", partnerCustomerId);
          }
          fieldValuesMap = fieldMapBuilder.build();
        }
      }
    }
    return fieldValuesMap;
  }

  public String getFieldValue(String fieldName) {
    return getFieldValuesMap().get(fieldName);
  }

  @Override
  public String toString() {
    return CUSTOMER_ID_USER_LIST_ID_PARTNER_CUSTOMER_ID.instantiate(
        "customer_id",
        customerId,
        "user_list_id",
        userListId,
        "partner_customer_id",
        partnerCustomerId);
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o == this) {
      return true;
    }
    if (o != null && getClass() == o.getClass()) {
      PartnerMatchUserListViewName that = ((PartnerMatchUserListViewName) o);
      return Objects.equals(this.customerId, that.customerId)
          && Objects.equals(this.userListId, that.userListId)
          && Objects.equals(this.partnerCustomerId, that.partnerCustomerId);
    }
    return false;
  }

  @Override
  public int hashCode() {
    int h = 1;
    h *= 1000003;
    h ^= Objects.hashCode(customerId);
    h *= 1000003;
    h ^= Objects.hashCode(userListId);
    h *= 1000003;
    h ^= Objects.hashCode(partnerCustomerId);
    return h;
  }

  /**
   * Builder for
   * customers/{customer_id}/partnerMatchUserListViews/{user_list_id}~{partner_customer_id}.
   */
  public static class Builder {
    private String customerId;
    private String userListId;
    private String partnerCustomerId;

    protected Builder() {}

    public String getCustomerId() {
      return customerId;
    }

    public String getUserListId() {
      return userListId;
    }

    public String getPartnerCustomerId() {
      return partnerCustomerId;
    }

    public Builder setCustomerId(String customerId) {
      this.customerId = customerId;
      return this;
    }

    public Builder setUserListId(String userListId) {
      this.userListId = userListId;
      return this;
    }

    public Builder setPartnerCustomerId(String partnerCustomerId) {
      this.partnerCustomerId = partnerCustomerId;
      return this;
    }

    private Builder(PartnerMatchUserListViewName partnerMatchUserListViewName) {
      this.customerId = partnerMatchUserListViewName.customerId;
      this.userListId = partnerMatchUserListViewName.userListId;
      this.partnerCustomerId = partnerMatchUserListViewName.partnerCustomerId;
    }

    public PartnerMatchUserListViewName build() {
      return new PartnerMatchUserListViewName(this);
    }
  }
}
