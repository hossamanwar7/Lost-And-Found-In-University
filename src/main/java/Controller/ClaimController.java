package Controller;

import Service.ClaimService;
import Service.ClaimRequest;

import  model.Claim;
import  model.ClaimEvidence;

import java.util.List;

public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }


    // USER OPERATIONS

    // Submit Claim
    public Claim submitClaim(ClaimRequest request) {

        return claimService.submitClaim(request);
    }

    // Get Claim By ID
    public Claim getClaimById(int claimId, int requesterId) {

        return claimService.getById(claimId, requesterId);
    }

    // Get My Claims
    public List<Claim> getMyClaims(int userId) {
        return claimService.getMyClaims(userId);
    }

    // Get Claim Evidence
    public List<ClaimEvidence> getEvidence(int claimId, int requesterId) {
        return claimService.getEvidence(claimId, requesterId);
    }

    // Cancel Own Claim
    public void cancelClaim(int claimId, int userId) {

        claimService.cancelClaim(claimId, userId);
    }


     // ADMIN OPERATIONS

    // Get Pending Claims
    public List<Claim> getPendingClaims(int adminId) {

        return claimService.getPendingClaims(adminId);
    }

    // Approve Claim
    public void approveClaim(int claimId, int reviewerId, String notes) {
        claimService.approveClaim(claimId, reviewerId, notes);
    }

    // Reject Claim
    public void rejectClaim(int claimId, int reviewerId, String reason) {
        claimService.rejectClaim(claimId, reviewerId, reason);
    }

    // Mark Item As Returned
    public void markReturned(int claimId, int adminId) {

        claimService.markReturned(claimId, adminId);
    }
}