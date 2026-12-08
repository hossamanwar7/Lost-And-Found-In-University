package Service;

import dao.MatchingDAO;
import model.ItemSearchResult;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MatchingService {

    private static final int MIN_MATCH_SCORE = 60;

    private final MatchingDAO matchingDAO;
    private final NotificationService notificationService;

    public MatchingService(
            MatchingDAO matchingDAO,
            NotificationService notificationService
    ) {

        this.matchingDAO = matchingDAO;
        this.notificationService = notificationService;
    }

    // =========================================
    // 1. FIND LOST MATCHES FOR A FOUND ITEM
    // =========================================
    //
    public List<ItemSearchResult> findMatchesForFoundItem(Connection con, int foundItemId)
    {

        validateItemId(foundItemId);

        List<ItemSearchResult> matches =
                matchingDAO.findLostMatchesForFoundItem(
                        con,
                        foundItemId
                );

        return filterAndSortMatches(matches);
    }

    // =========================================
    // 2. FIND FOUND MATCHES FOR A LOST ITEM
    // =========================================

    public List<ItemSearchResult> findMatchesForLostItem(
            Connection con,
            int lostItemId
    ) {

        validateItemId(lostItemId);

        List<ItemSearchResult> matches =
                matchingDAO.findFoundMatchesForLostItem(
                        con,
                        lostItemId
                );

        return filterAndSortMatches(matches);
    }

    // =========================================
    // 3. NOTIFY LOST ITEM OWNERS
    // =========================================

    public void notifyLostMatches(Connection con, int foundItemId) {

        List<ItemSearchResult> matches =
                findMatchesForFoundItem(con, foundItemId);

        for (ItemSearchResult match : matches) {

            if (match.matchScore < MIN_MATCH_SCORE) {
                continue;
            }

            String title = "Possible Item Match";

            String message =
                    "A possible matching found item was reported: "
                            + match.itemName
                            + ". Match score: "
                            + match.matchScore
                            + "%.";

            // Notification handling is performed
            // by the report workflow using NotificationService.
        }
    }

    // =========================================
    // 4. NOTIFY FOUND ITEM OWNERS
    // =========================================

    public void notifyFoundMatches(Connection con, int lostItemId) {

        List<ItemSearchResult> matches =
                findMatchesForLostItem(con, lostItemId);

        for (ItemSearchResult match : matches) {

            if (match.matchScore < MIN_MATCH_SCORE) {
                continue;
            }

            String title = "Possible Item Match";

            String message =
                    "A possible matching lost item was reported: "
                            + match.itemName
                            + ". Match score: "
                            + match.matchScore
                            + "%.";

            // Notification handling is performed
            // by the report workflow using NotificationService.
        }
    }

    // =========================================
    // 5. FILTER AND SORT MATCHES
    // =========================================

    private List<ItemSearchResult> filterAndSortMatches(
            List<ItemSearchResult> matches ) {

        if (matches == null || matches.isEmpty()) {
            return new ArrayList<>();
        }

        List<ItemSearchResult> filtered =
                new ArrayList<>();

        for (ItemSearchResult match : matches) {

            if (match == null) {
                continue;
            }

            if (match.matchScore >= MIN_MATCH_SCORE) {
                filtered.add(match);
            }
        }

        filtered.sort(Comparator.comparingInt((ItemSearchResult item) -> item.matchScore
                ).reversed()
        );

        return filtered;
    }

    // =========================================
    // 6. VALIDATION
    // =========================================

    private void validateItemId(int itemId) {

        if (itemId <= 0) {

            throw new IllegalArgumentException(
                    "Item ID must be greater than zero."
            );
        }
    }

    // =========================================
    // 7. MATCH SCORE CONSTANT
    // =========================================

    public int getMinimumMatchScore() {

        return MIN_MATCH_SCORE;
    }
}