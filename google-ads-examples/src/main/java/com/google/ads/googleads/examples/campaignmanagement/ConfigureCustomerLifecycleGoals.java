// Copyright 2026 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     https://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.google.ads.googleads.examples.campaignmanagement;

import com.beust.jcommander.Parameter;
import com.google.ads.googleads.examples.utils.ArgumentNames;
import com.google.ads.googleads.examples.utils.CodeSampleParams;
import com.google.ads.googleads.lib.GoogleAdsClient;
import com.google.ads.googleads.lib.utils.FieldMasks;
import com.google.ads.googleads.v26.common.CampaignGoalSettings.CampaignLoyaltyRetentionGoalSettings;
import com.google.ads.googleads.v26.common.CampaignGoalSettings.CampaignNewCustomerAcquisitionGoalSettings;
import com.google.ads.googleads.v26.common.CampaignGoalSettings.CampaignRetentionGoalSettings;
import com.google.ads.googleads.v26.common.CustomerLifecycleOptimizationValueSettings;
import com.google.ads.googleads.v26.common.GoalSetting.LoyaltyRetentionGoal;
import com.google.ads.googleads.v26.common.GoalSetting.NewCustomerAcquisitionGoal;
import com.google.ads.googleads.v26.common.GoalSetting.RetentionGoal;
import com.google.ads.googleads.v26.enums.CustomerLifecycleOptimizationModeEnum.CustomerLifecycleOptimizationMode;
import com.google.ads.googleads.v26.errors.GoogleAdsError;
import com.google.ads.googleads.v26.errors.GoogleAdsException;
import com.google.ads.googleads.v26.resources.CampaignGoalConfig;
import com.google.ads.googleads.v26.resources.Goal;
import com.google.ads.googleads.v26.services.CampaignGoalConfigOperation;
import com.google.ads.googleads.v26.services.CampaignGoalConfigServiceClient;
import com.google.ads.googleads.v26.services.GoalOperation;
import com.google.ads.googleads.v26.services.GoalServiceClient;
import com.google.ads.googleads.v26.services.MutateCampaignGoalConfigResult;
import com.google.ads.googleads.v26.services.MutateCampaignGoalConfigsResponse;
import com.google.ads.googleads.v26.services.MutateGoalResult;
import com.google.ads.googleads.v26.services.MutateGoalsResponse;
import com.google.ads.googleads.v26.utils.ResourceNames;
import com.google.common.collect.ImmutableList;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * Configures account-level customer lifecycle goals (New Customer Acquisition, Customer Retention,
 * and Loyalty Retention) using {@code GoalService} and attaches campaign-level configurations using
 * {@code CampaignGoalConfigService}.
 *
 * <p>Prerequisites:
 *
 * <ul>
 *   <li>An account can have at most one {@link Goal} per lifecycle goal type, and {@code
 *       GoalService} does not support removing goals. Re-running creation on an account that
 *       already has a goal of that type fails with {@code GoalError.*_GOAL_ALREADY_EXISTS}; query
 *       existing goals with {@code GoogleAdsService} and update them instead.
 *   <li>Pass a Performance Max or Shopping campaign ID when enabling {@code
 *       --configureRetentionGoal} or {@code --configureLoyaltyGoal}. Loyalty member benefits in
 *       PLAs are not supported on Search campaigns, and Customer Retention requires Customer Match
 *       user list eligibility.
 *   <li>If your account uses cross-account conversion tracking, configure account-level {@link
 *       Goal} resources in the conversion manager account while keeping {@link CampaignGoalConfig}
 *       resources in the client advertising account. This example uses a single {@code
 *       --customerId} for both services.
 * </ul>
 */
public class ConfigureCustomerLifecycleGoals {

  private static class ConfigureCustomerLifecycleGoalsParams extends CodeSampleParams {

    @Parameter(names = ArgumentNames.CUSTOMER_ID, required = true)
    private Long customerId;

    @Parameter(
        names = ArgumentNames.CAMPAIGN_ID,
        required = true,
        description =
            "The ID of a supported campaign (for example, Performance Max or Shopping) to attach"
                + " the lifecycle goal configuration to.")
    private Long campaignId;

    @Parameter(
        names = ArgumentNames.CONFIGURE_RETENTION_GOAL,
        arity = 1,
        description =
            "A boolean value indicating whether to also configure a Customer Retention goal and"
                + " campaign config.")
    private boolean configureRetentionGoal = false;

    @Parameter(
        names = ArgumentNames.CONFIGURE_LOYALTY_GOAL,
        arity = 1,
        description =
            "A boolean value indicating whether to also configure a Loyalty Retention goal and"
                + " campaign config (requires a Performance Max or Shopping campaign for PLA"
                + " benefits).")
    private boolean configureLoyaltyGoal = false;
  }

  public static void main(String[] args) {
    ConfigureCustomerLifecycleGoalsParams params = new ConfigureCustomerLifecycleGoalsParams();
    if (!params.parseArguments(args)) {
      // Either pass the required parameters for this example on the command line, or insert them
      // into the code here. See the parameter class definition above for descriptions.
      params.customerId = Long.parseLong("INSERT_CUSTOMER_ID_HERE");
      params.campaignId = Long.parseLong("INSERT_CAMPAIGN_ID_HERE");
      // Optional: Uncomment to also configure Customer Retention or Loyalty Retention goals.
      // params.configureRetentionGoal = true;
      // params.configureLoyaltyGoal = true;
    }

    GoogleAdsClient googleAdsClient = null;
    try {
      googleAdsClient = GoogleAdsClient.newBuilder().fromPropertiesFile().build();
    } catch (FileNotFoundException fnfe) {
      System.err.printf(
          "Failed to load GoogleAdsClient configuration from file. Exception: %s%n", fnfe);
      System.exit(1);
    } catch (IOException ioe) {
      System.err.printf("Failed to create GoogleAdsClient. Exception: %s%n", ioe);
      System.exit(1);
    }

    try {
      new ConfigureCustomerLifecycleGoals()
          .runExample(
              googleAdsClient,
              params.customerId,
              params.campaignId,
              params.configureRetentionGoal,
              params.configureLoyaltyGoal);
    } catch (GoogleAdsException gae) {
      // GoogleAdsException is the base class for most exceptions thrown by an API request.
      // Instances of this exception have a message and a GoogleAdsFailure that contains a
      // collection of GoogleAdsErrors that indicate the underlying causes of the
      // GoogleAdsException.
      System.err.printf(
          "Request ID %s failed due to GoogleAdsException. Underlying errors:%n",
          gae.getRequestId());
      int i = 0;
      for (GoogleAdsError googleAdsError : gae.getGoogleAdsFailure().getErrorsList()) {
        System.err.printf("  Error %d: %s%n", i++, googleAdsError);
      }
      System.exit(1);
    }
  }

  /**
   * Runs the example.
   *
   * @param googleAdsClient the Google Ads API client.
   * @param customerId the client customer ID.
   * @param campaignId the campaign ID to attach the lifecycle goal config to.
   * @param configureRetentionGoal whether to also configure a Customer Retention goal.
   * @param configureLoyaltyGoal whether to also configure a Loyalty Retention goal.
   * @throws GoogleAdsException if an API request failed with one or more service errors.
   */
  private void runExample(
      GoogleAdsClient googleAdsClient,
      long customerId,
      long campaignId,
      boolean configureRetentionGoal,
      boolean configureLoyaltyGoal) {
    String campaignResourceName = ResourceNames.campaign(customerId, campaignId);

    // Note: Each helper below creates its own service client and sends a single operation so the
    // [START]/[END] snippets remain self-contained. In production code, reuse GoalServiceClient
    // and CampaignGoalConfigServiceClient instances across requests and batch independent
    // operations into a single mutate call.
    String ncaGoalResourceName = createNcaGoal(googleAdsClient, customerId);
    updateNcaGoal(googleAdsClient, customerId, ncaGoalResourceName);
    createCampaignNcaConfig(
        googleAdsClient, customerId, ncaGoalResourceName, campaignResourceName);

    if (configureRetentionGoal) {
      String retentionGoalResourceName = createRetentionGoal(googleAdsClient, customerId);
      createCampaignRetentionConfig(
          googleAdsClient, customerId, retentionGoalResourceName, campaignResourceName);
    }

    if (configureLoyaltyGoal) {
      String loyaltyGoalResourceName = createLoyaltyRetentionGoal(googleAdsClient, customerId);
      createCampaignLoyaltyRetentionConfig(
          googleAdsClient, customerId, loyaltyGoalResourceName, campaignResourceName);
    }
  }

  /**
   * Creates an account-level New Customer Acquisition (NCA) goal.
   *
   * @param googleAdsClient the Google Ads API client.
   * @param customerId the client customer ID.
   * @return the resource name of the created Goal.
   */
  // [START create_nca_goal]
  private String createNcaGoal(GoogleAdsClient googleAdsClient, long customerId) {
    // Do not set goalType; it is output-only and inferred from newCustomerAcquisitionGoalSettings.
    Goal goal =
        Goal.newBuilder()
            .setNewCustomerAcquisitionGoalSettings(
                NewCustomerAcquisitionGoal.newBuilder()
                    .setValueSettings(
                        CustomerLifecycleOptimizationValueSettings.newBuilder()
                            .setAdditionalValue(50.0)
                            // High lifetime value must be greater than additionalValue.
                            .setAdditionalHighLifetimeValue(100.0)))
            .build();

    GoalOperation operation = GoalOperation.newBuilder().setCreate(goal).build();

    try (GoalServiceClient goalServiceClient =
        googleAdsClient.getLatestVersion().createGoalServiceClient()) {
      MutateGoalsResponse response =
          goalServiceClient.mutateGoals(Long.toString(customerId), ImmutableList.of(operation));
      String resourceName = response.getResults(0).getResourceName();
      System.out.printf("Created New Customer Acquisition goal: '%s'.%n", resourceName);
      return resourceName;
    }
  }
  // [END create_nca_goal]

  /**
   * Updates value settings on an existing New Customer Acquisition goal.
   *
   * @param googleAdsClient the Google Ads API client.
   * @param customerId the client customer ID.
   * @param goalResourceName the resource name of the existing NCA Goal.
   */
  // [START update_nca_goal]
  private void updateNcaGoal(
      GoogleAdsClient googleAdsClient, long customerId, String goalResourceName) {
    Goal goal =
        Goal.newBuilder()
            .setResourceName(goalResourceName)
            .setNewCustomerAcquisitionGoalSettings(
                NewCustomerAcquisitionGoal.newBuilder()
                    .setValueSettings(
                        CustomerLifecycleOptimizationValueSettings.newBuilder()
                            .setAdditionalValue(55.0)
                            .setAdditionalHighLifetimeValue(110.0)))
            .build();

    GoalOperation operation =
        GoalOperation.newBuilder()
            .setUpdate(goal)
            .setUpdateMask(FieldMasks.allSetFieldsOf(goal))
            .build();

    try (GoalServiceClient goalServiceClient =
        googleAdsClient.getLatestVersion().createGoalServiceClient()) {
      MutateGoalsResponse response =
          goalServiceClient.mutateGoals(Long.toString(customerId), ImmutableList.of(operation));
      for (MutateGoalResult result : response.getResultsList()) {
        System.out.printf(
            "Updated New Customer Acquisition goal: '%s'.%n", result.getResourceName());
      }
    }
  }
  // [END update_nca_goal]

  /**
   * Creates an account-level Customer Retention goal.
   *
   * @param googleAdsClient the Google Ads API client.
   * @param customerId the client customer ID.
   * @return the resource name of the created Goal.
   */
  // [START create_retention_goal]
  private String createRetentionGoal(GoogleAdsClient googleAdsClient, long customerId) {
    // Do not set goalType; it is output-only and inferred from retentionGoalSettings.
    Goal goal =
        Goal.newBuilder()
            .setRetentionGoalSettings(
                RetentionGoal.newBuilder()
                    .setValueSettings(
                        CustomerLifecycleOptimizationValueSettings.newBuilder()
                            .setAdditionalValue(50.0)
                            // High lifetime value must be greater than additionalValue.
                            .setAdditionalHighLifetimeValue(100.0)))
            .build();

    GoalOperation operation = GoalOperation.newBuilder().setCreate(goal).build();

    try (GoalServiceClient goalServiceClient =
        googleAdsClient.getLatestVersion().createGoalServiceClient()) {
      MutateGoalsResponse response =
          goalServiceClient.mutateGoals(Long.toString(customerId), ImmutableList.of(operation));
      String resourceName = response.getResults(0).getResourceName();
      System.out.printf("Created Customer Retention goal: '%s'.%n", resourceName);
      return resourceName;
    }
  }
  // [END create_retention_goal]

  /**
   * Creates an account-level Loyalty Retention goal.
   *
   * @param googleAdsClient the Google Ads API client.
   * @param customerId the client customer ID.
   * @return the resource name of the created Goal.
   */
  // [START create_loyalty_retention_goal]
  private String createLoyaltyRetentionGoal(GoogleAdsClient googleAdsClient, long customerId) {
    // Do not set goalType; it is output-only and inferred from loyaltyRetentionGoalSettings.
    Goal goal =
        Goal.newBuilder()
            .setLoyaltyRetentionGoalSettings(
                LoyaltyRetentionGoal.newBuilder()
                    .setValueSettings(
                        CustomerLifecycleOptimizationValueSettings.newBuilder()
                            .setValueMultiplier(1.5)))
            .build();

    GoalOperation operation = GoalOperation.newBuilder().setCreate(goal).build();

    try (GoalServiceClient goalServiceClient =
        googleAdsClient.getLatestVersion().createGoalServiceClient()) {
      MutateGoalsResponse response =
          goalServiceClient.mutateGoals(Long.toString(customerId), ImmutableList.of(operation));
      String resourceName = response.getResults(0).getResourceName();
      System.out.printf("Created Loyalty Retention goal: '%s'.%n", resourceName);
      return resourceName;
    }
  }
  // [END create_loyalty_retention_goal]

  /**
   * Creates a CampaignGoalConfig for New Customer Acquisition (NCA).
   *
   * @param googleAdsClient the Google Ads API client.
   * @param customerId the client customer ID.
   * @param goalResourceName the resource name of an existing NCA Goal.
   * @param campaignResourceName the resource name of an existing Campaign.
   */
  // [START create_campaign_nca_config]
  private void createCampaignNcaConfig(
      GoogleAdsClient googleAdsClient,
      long customerId,
      String goalResourceName,
      String campaignResourceName) {
    CampaignGoalConfig goalConfig =
        CampaignGoalConfig.newBuilder()
            .setCampaign(campaignResourceName)
            .setGoal(goalResourceName)
            .setCampaignNewCustomerAcquisitionSettings(
                CampaignNewCustomerAcquisitionGoalSettings.newBuilder()
                    // Set the target option to target both new and existing customers.
                    .setTargetOption(CustomerLifecycleOptimizationMode.TARGET_ALL)
                    // Optionally override value settings. Set only additionalValue so this
                    // configuration works across all eligible campaign types.
                    .setValueSettingsOverride(
                        CustomerLifecycleOptimizationValueSettings.newBuilder()
                            .setAdditionalValue(60.0)))
            .build();

    CampaignGoalConfigOperation operation =
        CampaignGoalConfigOperation.newBuilder().setCreate(goalConfig).build();

    try (CampaignGoalConfigServiceClient campaignGoalConfigServiceClient =
        googleAdsClient.getLatestVersion().createCampaignGoalConfigServiceClient()) {
      MutateCampaignGoalConfigsResponse response =
          campaignGoalConfigServiceClient.mutateCampaignGoalConfigs(
              Long.toString(customerId), ImmutableList.of(operation));
      for (MutateCampaignGoalConfigResult result : response.getResultsList()) {
        System.out.printf("Created campaign NCA goal config: '%s'.%n", result.getResourceName());
      }
    }
  }
  // [END create_campaign_nca_config]

  /**
   * Creates a CampaignGoalConfig for Customer Retention.
   *
   * @param googleAdsClient the Google Ads API client.
   * @param customerId the client customer ID.
   * @param goalResourceName the resource name of an existing Retention Goal.
   * @param campaignResourceName the resource name of an existing Campaign.
   */
  // [START create_campaign_retention_config]
  private void createCampaignRetentionConfig(
      GoogleAdsClient googleAdsClient,
      long customerId,
      String goalResourceName,
      String campaignResourceName) {
    CampaignGoalConfig goalConfig =
        CampaignGoalConfig.newBuilder()
            .setCampaign(campaignResourceName)
            .setGoal(goalResourceName)
            .setCampaignRetentionSettings(
                CampaignRetentionGoalSettings.newBuilder()
                    // Defaults to TARGET_ALL. Setting TARGET_SPECIFIC (retention-only mode)
                    // requires allowlist access, disallows value overrides, and cannot be combined
                    // with NCA or Loyalty Retention value configs on the same campaign.
                    .setTargetOption(CustomerLifecycleOptimizationMode.TARGET_ALL))
            .build();

    CampaignGoalConfigOperation operation =
        CampaignGoalConfigOperation.newBuilder().setCreate(goalConfig).build();

    try (CampaignGoalConfigServiceClient campaignGoalConfigServiceClient =
        googleAdsClient.getLatestVersion().createCampaignGoalConfigServiceClient()) {
      MutateCampaignGoalConfigsResponse response =
          campaignGoalConfigServiceClient.mutateCampaignGoalConfigs(
              Long.toString(customerId), ImmutableList.of(operation));
      for (MutateCampaignGoalConfigResult result : response.getResultsList()) {
        System.out.printf(
            "Created campaign retention goal config: '%s'.%n", result.getResourceName());
      }
    }
  }
  // [END create_campaign_retention_config]

  /**
   * Creates a CampaignGoalConfig for Loyalty Retention.
   *
   * @param googleAdsClient the Google Ads API client.
   * @param customerId the client customer ID.
   * @param goalResourceName the resource name of an existing Loyalty Goal.
   * @param campaignResourceName the resource name of an existing Campaign.
   */
  // [START create_campaign_loyalty_retention_config]
  private void createCampaignLoyaltyRetentionConfig(
      GoogleAdsClient googleAdsClient,
      long customerId,
      String goalResourceName,
      String campaignResourceName) {
    CampaignGoalConfig goalConfig =
        CampaignGoalConfig.newBuilder()
            .setCampaign(campaignResourceName)
            .setGoal(goalResourceName)
            .setCampaignLoyaltyRetentionSettings(
                CampaignLoyaltyRetentionGoalSettings.newBuilder()
                    // Enable bid adjustments and targeted loyalty benefits in PLAs.
                    // Note: showTargetedLoyaltyMemberBenefitsInPla is supported for Performance
                    // Max and Shopping campaigns, not Search campaigns.
                    .setEnableBidAdjustmentsForLoyaltyMembers(true)
                    .setShowTargetedLoyaltyMemberBenefitsInPla(true))
            .build();

    CampaignGoalConfigOperation operation =
        CampaignGoalConfigOperation.newBuilder().setCreate(goalConfig).build();

    try (CampaignGoalConfigServiceClient campaignGoalConfigServiceClient =
        googleAdsClient.getLatestVersion().createCampaignGoalConfigServiceClient()) {
      MutateCampaignGoalConfigsResponse response =
          campaignGoalConfigServiceClient.mutateCampaignGoalConfigs(
              Long.toString(customerId), ImmutableList.of(operation));
      for (MutateCampaignGoalConfigResult result : response.getResultsList()) {
        System.out.printf(
            "Created campaign loyalty retention goal config: '%s'.%n", result.getResourceName());
      }
    }
  }
  // [END create_campaign_loyalty_retention_config]
}
