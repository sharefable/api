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
exports.usecase_demoOpenedMultipleTimesByMultipleUsersAcrossDifferentSessions = usecase_demoOpenedMultipleTimesByMultipleUsersAcrossDifferentSessions;
exports.usecase_ctaClickedMultipleTimesByMultipleUsersAcrossDifferentSessions = usecase_ctaClickedMultipleTimesByMultipleUsersAcrossDifferentSessions;
const utils_1 = require("./utils");
function usecase_demoOpenedMultipleTimesByMultipleUsersAcrossDifferentSessions() {
    return __awaiter(this, void 0, void 0, function* () {
        const logs = [
            { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'demo_opened', payload: {}, ec: 'ac' },
            { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'demo_opened', payload: {}, ec: 'ac' },
            { aid: 'aid2', sid: 'sid3', evtt: +new Date(), tz: 'PST', eni: 2, ent: 100, enc: 'ac', offset: 0, event: 'demo_opened', payload: {}, ec: 'ac' }
        ];
        yield (0, utils_1.req)(logs);
    });
}
function usecase_ctaClickedMultipleTimesByMultipleUsersAcrossDifferentSessions() {
    return __awaiter(this, void 0, void 0, function* () {
        const logs = [
            { aid: 'aid1', sid: 'sid1', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'cta_clicked', payload: {
                    source: 'ann-btn', btnId: 'btn1', sourceId: 'src1', sourceType: 'ann', btnText: 'Click Here', url: 'https://example.com'
                }, ec: 'ac' },
            { aid: 'aid1', sid: 'sid2', evtt: +new Date(), tz: 'IST', eni: 1, ent: 100, enc: 'ac', offset: 0, event: 'cta_clicked', payload: {
                    source: 'ann-btn', btnId: 'btn1', sourceId: 'src1', sourceType: 'ann', btnText: 'Click Here', url: 'https://home.example.com'
                }, ec: 'ac' },
        ];
        yield (0, utils_1.req)(logs);
    });
}
