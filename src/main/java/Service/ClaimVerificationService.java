package Service;

import model.Claim;
import model.ClaimEvidence;

import java.util.List;

public class ClaimVerificationService {

    private final ClaimService claimService;

    public ClaimVerificationService(ClaimService claimService) {
        this.claimService = claimService;
    }

    // Get all pending claims for admin review
    public List<Claim> getPendingClaims(int adminID) {
        return claimService.getPendingClaims(adminID);
    }

    // Get evidence submitted with a specific claim
    public List<ClaimEvidence> getEvidence(int claimID, int adminID) {

        // Verify that the requester is an admin
        claimService.getPendingClaims(adminID);

        return claimService.getEvidence(claimID, adminID);
    }

    // Approve a claim
    public void approveClaim(
            int claimID,
            int adminID,
            String reviewNotes
    ) {
        claimService.approveClaim(claimID, adminID, reviewNotes);
    }

    // Reject a claim
    public void rejectClaim(
            int claimID,
            int adminID,
            String reviewNotes
    ) {
        claimService.rejectClaim(claimID, adminID, reviewNotes);
    }
}