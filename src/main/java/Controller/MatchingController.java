package Controller;

import Service.MatchingService;
import  model.ItemSearchResult;

import java.sql.Connection;
import java.util.List;

public class MatchingController {

    private final MatchingService matchingService;

    public MatchingController(MatchingService matchingService) {

        if (matchingService == null) {
            throw new IllegalArgumentException(
                    "MatchingService cannot be null"
            );
        }

        this.matchingService = matchingService;
    }

    // Find possible lost item matches for a found item
    public List<ItemSearchResult> findMatchesForFoundItem(
            Connection con,
            int foundItemId
    ) {
        return matchingService.findMatchesForFoundItem(
                con,
                foundItemId );
    }

    // Find possible found item matches for a lost item
    public List<ItemSearchResult> findMatchesForLostItem(
            Connection con,
            int lostItemId
    ) {
        return matchingService.findMatchesForLostItem(
                con,
                lostItemId );
    }

    // Send notifications for matching lost items
    public void notifyLostMatches(
            Connection con,
            int foundItemId
    ) {
        matchingService.notifyLostMatches(
                con,
                foundItemId
        );
    }

    // Send notifications for matching found items
    public void notifyFoundMatches(
            Connection con,
            int lostItemId
    ) {
        matchingService.notifyFoundMatches(
                con,
                lostItemId
        );
    }
}