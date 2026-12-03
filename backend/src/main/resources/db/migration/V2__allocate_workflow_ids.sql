-- V1 accepts caller-supplied bigint keys. Allocate new keys above existing data.
LOCK TABLE "PropertyOffers", "Favorites", "LeaseApplications", "ApplicationComments"
    IN SHARE ROW EXCLUSIVE MODE;

CREATE SEQUENCE workflow_id_seq;
SELECT setval('workflow_id_seq', greatest(
    1,
    (SELECT max(offer_id) FROM "PropertyOffers"),
    (SELECT max(favorite_id) FROM "Favorites"),
    (SELECT max(application_id) FROM "LeaseApplications"),
    (SELECT max(comment_id) FROM "ApplicationComments")
), true);
