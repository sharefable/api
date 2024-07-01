"use strict";
var __awaiter = (this && this.__awaiter) || function (thisArg, _arguments, P, generator) {
    function adopt(value) { return value instanceof P ? value : new P(function (resolve) { resolve(value); }); }
    return new (P || (P = Promise))(function (resolve, reject) {
        function fulfilled(value) { try { step(generator.next(value)); } catch (e) { reject(e); } }
        function rejected(value) { try { step(generator["throw"](value)); } catch (e) { reject(e); } }
        function step(result) { result.done ? resolve(result.value) : adopt(result.value).then(fulfilled, rejected); }
        step((generator = generator.apply(thisArg, _arguments || [])).next());
    });
};
Object.defineProperty(exports, "__esModule", { value: true });
exports.usecase_updateHouseLeadMetrics = usecase_updateHouseLeadMetrics;
exports.usecase_demoOpenedMultipleTimesByMultipleUsersAcrossDifferentSessions = usecase_demoOpenedMultipleTimesByMultipleUsersAcrossDifferentSessions;
exports.usecase_ctaClickedMultipleTimesByMultipleUsersAcrossDifferentSessions = usecase_ctaClickedMultipleTimesByMultipleUsersAcrossDifferentSessions;
exports.usecase_userAssignMultipleTimesWithDifferentFields = usecase_userAssignMultipleTimesWithDifferentFields;
exports.usecase_userAssignMultipleTimesWithDifferentAidAndPkVal = usecase_userAssignMultipleTimesWithDifferentAidAndPkVal;
exports.usecase_timeSpentInAnnAndCompletion = usecase_timeSpentInAnnAndCompletion;
const utils_1 = require("./utils");
function usecase_updateHouseLeadMetrics() {
    return __awaiter(this, void 0, void 0, function* () {
        // const logs1: (Event_DemoOpened | Event_CtaClicked | Event_UserAssign | Event_TimeSpentInAnn | Event_Completion)[] = [
        //   // opened the demo
        //   { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'demo_opened', payload: {} },
        //   // with query parameter sending lead information
        //   { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'user_assign', payload: {
        //     pk_val: 'john.doe@example.com', pk_field: 'email'
        //   }},
        //   // then fills up lead form
        //   { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'user_assign', payload: {
        //     pk_val: 'john.doe@example.com', pk_field: 'email', given_name: 'John', family_name: 'Doe', phone: '1234567890'
        //   }},
        //   // spend 8 seconds in annotation
        //   { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 5, event: 'time_spent_in_ann', payload: {
        //     annType: 'leadform', annId: 'ann1'
        //   }, targetId: 'ann1' },
        //   { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 8, event: 'time_spent_in_ann', payload: {
        //     annType: 'leadform', annId: 'ann1'
        //   }, targetId: 'ann1' },
        //   // completion 2% completion
        //   { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 2, event: 'completion', payload: { }, targetId: '1' },
        // ];
        // entity metrics
        // time per annotation and completion
        // trigger the pipeline
        // house_lead_merge
        // house_lead_metrics
        // truncate
        // await req(logs1);
        const logs2 = [
            // opened the demo again
            { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'demo_opened', payload: {} },
            // same lead form fill up
            { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'user_assign', payload: {
                    pk_val: 'john.doe@example.com', pk_field: 'email'
                } },
            // spend 12 seconds in an annotation
            { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 5, event: 'time_spent_in_ann', payload: {
                    annType: 'leadform', annId: 'ann1'
                }, targetId: 'ann1' },
            { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 10, event: 'time_spent_in_ann', payload: {
                    annType: 'leadform', annId: 'ann1'
                }, targetId: 'ann1' },
            { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 12, event: 'time_spent_in_ann', payload: {
                    annType: 'leadform', annId: 'ann1'
                }, targetId: 'ann1' },
            // completion 2% completion
            { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 2, event: 'completion', payload: {}, targetId: '1' },
            // spend 4 seconds in another annotation
            { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 4, event: 'time_spent_in_ann', payload: {
                    annType: 'leadform', annId: 'ann2'
                }, targetId: 'ann2' },
            // completion 8% completion
            { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 8, event: 'completion', payload: {}, targetId: '1' },
            // cta clicked
            { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 10, event: 'cta_clicked', payload: {
                    source: 'ann-btn', btnId: 'btn1', sourceId: 'src1', sourceType: 'ann', btnText: 'Click Here', url: 'https://example.com'
                } },
        ];
        yield (0, utils_1.req)(logs2);
    });
}
function usecase_demoOpenedMultipleTimesByMultipleUsersAcrossDifferentSessions() {
    return __awaiter(this, void 0, void 0, function* () {
        const logs = [
            { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'demo_opened', payload: {} },
            // { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'demo_opened', payload: {}},
            // { aid: 'aid2', sid: 'sid3', evtt: +new Date(), tz: 'PST', eni: 2, ent: 100, enc: 'ac', offset: 0, event: 'demo_opened', payload: {}}
        ];
        yield (0, utils_1.req)(logs);
    });
}
function usecase_ctaClickedMultipleTimesByMultipleUsersAcrossDifferentSessions() {
    return __awaiter(this, void 0, void 0, function* () {
        // 1 user clicks the cta multiple times. Still it should be computed as 1 conversion
        const logs = [
            { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'cta_clicked', payload: {
                    source: 'ann-btn', btnId: 'btn1', sourceId: 'src1', sourceType: 'ann', btnText: 'Click Here', url: 'https://example.com'
                } },
            { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'cta_clicked', payload: {
                    source: 'ann-btn', btnId: 'btn1', sourceId: 'src1', sourceType: 'ann', btnText: 'Click Here', url: 'https://home.example.com'
                } },
        ];
        yield (0, utils_1.req)(logs);
    });
}
function usecase_userAssignMultipleTimesWithDifferentFields() {
    return __awaiter(this, void 0, void 0, function* () {
        const logs = [
            { aid: 'aid1', sid: 'sid3', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'user_assign', payload: {
                    pk_val: 'john.doe@example.com', pk_field: 'email', given_name: 'John', family_name: 'Doe', email: 'john.doe@example.com'
                } },
            { aid: 'aid1', sid: 'sid4', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'user_assign', payload: {
                    pk_val: 'john.doe@example.com', pk_field: 'email', company: 'Acme'
                } },
        ];
        yield (0, utils_1.req)(logs);
    });
}
function usecase_userAssignMultipleTimesWithDifferentAidAndPkVal() {
    return __awaiter(this, void 0, void 0, function* () {
        const logs = [
            // Same user john.doe@example.com is assigned to aid2 and aid1.
            { aid: 'aid2', sid: 'sid5', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'user_assign', payload: {
                    pk_val: 'john.doe@example.com', pk_field: 'email', given_name: 'John', family_name: 'Doe', email: 'john.doe@example.com'
                } },
            // same user 2 aids
            { aid: 'aid3', sid: 'sid6', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'user_assign', payload: {
                    pk_val: 'john2.doe2@example.com', pk_field: 'email', company: 'Acme2'
                } },
            { aid: 'aid4', sid: 'sid7', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'user_assign', payload: {
                    pk_val: 'john2.doe2@example.com', pk_field: 'email', company: 'Acme3', phone: '1567890'
                } },
            { aid: 'aid4', sid: 'sid7', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'user_assign', payload: {
                    pk_val: 'john3.doe3@example.com', pk_field: 'email', company: 'Acme4', phone: '991567890'
                } },
        ];
        yield (0, utils_1.req)(logs);
    });
}
function usecase_timeSpentInAnnAndCompletion() {
    return __awaiter(this, void 0, void 0, function* () {
        const logs = [
            { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 5, event: 'time_spent_in_ann', payload: {
                    annType: 'video', annId: 'ann1'
                }, targetId: 'ann1' },
            { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 10, event: 'time_spent_in_ann', payload: {
                    annType: 'text', annId: 'ann2'
                }, targetId: 'ann1' },
            { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 12, event: 'time_spent_in_ann', payload: {
                    annType: 'leadform', annId: 'ann3'
                }, targetId: 'ann1' },
            { aid: 'aid2', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 3, event: 'time_spent_in_ann', payload: {
                    annType: 'video', annId: 'ann1'
                }, targetId: 'ann1' },
            { aid: 'aid2', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 5, event: 'time_spent_in_ann', payload: {
                    annType: 'text', annId: 'ann2'
                }, targetId: 'ann2' },
            { aid: 'aid2', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 8, event: 'time_spent_in_ann', payload: {
                    annType: 'text', annId: 'ann2'
                }, targetId: 'ann2' },
            { aid: 'aid1', sid: 'sid4', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 5, event: 'completion', payload: {}, targetId: 'tour1' },
            { aid: 'aid1', sid: 'sid4', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'acdt', offset: 8, event: 'completion', payload: {}, targetId: 'tour2' },
        ];
        yield (0, utils_1.req)(logs);
    });
}
