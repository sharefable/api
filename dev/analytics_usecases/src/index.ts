import * as usecase from './usecase';

(async () => {
  // await usecase.usecase_demoOpenedMultipleTimesByMultipleUsersAcrossDifferentSessions();
  // await usecase.usecase_ctaClickedMultipleTimesByMultipleUsersAcrossDifferentSessions();
  // await usecase.usecase_userAssignMultipleTimesWithDifferentFields();
  // await usecase.usecase_userAssignMultipleTimesWithDifferentAidAndPkVal();
  // await usecase.usecase_timeSpentInAnnAndCompletion();
  await usecase.usecase_updateHouseLeadMetrics();
})();
