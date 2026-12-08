package io.floci.testcontainers.gcp.services;

import com.google.api.gax.rpc.NotFoundException;
import com.google.cloud.billing.budgets.v1.Budget;
import com.google.cloud.billing.budgets.v1.BudgetAmount;
import com.google.cloud.billing.budgets.v1.BudgetServiceClient;
import com.google.cloud.billing.budgets.v1.BudgetServiceSettings;
import com.google.cloud.billing.budgets.v1.ThresholdRule;
import com.google.protobuf.FieldMask;
import com.google.type.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BillingBudgetsServiceTest extends AbstractServiceTest {

    private static final String BILLING_ACCOUNT = "billingAccounts/000000-AAAAAA-BBBBBB";

    @Test
    void shouldCreateUpdateAndDeleteBudget() throws Exception {
        String displayName = uniqueName("budget");

        try (BudgetServiceClient client = budgetServiceClient()) {
            Budget created = client.createBudget(BILLING_ACCOUNT, Budget.newBuilder()
                    .setDisplayName(displayName)
                    .setAmount(BudgetAmount.newBuilder()
                            .setSpecifiedAmount(Money.newBuilder().setCurrencyCode("USD").setUnits(100)))
                    .addThresholdRules(ThresholdRule.newBuilder().setThresholdPercent(0.9))
                    .build());
            assertThat(created.getName()).startsWith(BILLING_ACCOUNT + "/budgets/");

            Budget fetched = client.getBudget(created.getName());
            assertThat(fetched.getDisplayName()).isEqualTo(displayName);
            assertThat(fetched.getAmount().getSpecifiedAmount().getUnits()).isEqualTo(100);

            assertThat(client.listBudgets(BILLING_ACCOUNT).iterateAll())
                    .extracting(Budget::getName)
                    .contains(created.getName());

            Budget updated = client.updateBudget(fetched.toBuilder().setDisplayName(displayName + "-renamed").build(),
                    FieldMask.newBuilder().addPaths("display_name").build());
            assertThat(updated.getDisplayName()).isEqualTo(displayName + "-renamed");

            client.deleteBudget(created.getName());
            assertThatThrownBy(() -> client.getBudget(created.getName())).isInstanceOf(NotFoundException.class);
        }
    }

    private static BudgetServiceClient budgetServiceClient() throws Exception {
        // Floci GCP serves the Budget API over REST JSON only
        return BudgetServiceClient.create(BudgetServiceSettings.newHttpJsonBuilder()
                .setEndpoint(floci.getEndpoint())
                .setCredentialsProvider(noCredentials())
                .build());
    }
}
