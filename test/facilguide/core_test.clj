(ns facilguide.core-test
  (:require [clojure.test :refer :all]
            [facilguide.core :refer :all]))

(deftest detect-locale-test
  (testing "Spanish prefix"
    (is (= :es (detect-locale "/es/guia/iphone"))))
  (testing "French prefix"
    (is (= :fr (detect-locale "/fr/guides/setup"))))
  (testing "No prefix defaults to English"
    (is (= :en (detect-locale "/guides/setup"))))
  (testing "Unknown prefix defaults to English"
    (is (= :en (detect-locale "/de/guides/setup")))))

(deftest localized-path-test
  (testing "English has no prefix"
    (is (= "/guides/iphone" (localized-path :en "/guides/iphone"))))
  (testing "Spanish gets /es prefix"
    (is (= "/es/guides/iphone" (localized-path :es "/guides/iphone"))))
  (testing "Italian gets /it prefix"
    (is (= "/it/guides/iphone" (localized-path :it "/guides/iphone")))))

(deftest hreflang-tags-test
  (testing "Produces tags for all locales plus x-default"
    (let [tags (hreflang-tags "/guides/iphone")]
      (is (= 6 (count tags)))
      (is (some #(= "x-default" (:hreflang %)) tags)))))

(deftest locale-switcher-data-test
  (testing "Returns entry for each locale"
    (is (= 5 (count (locale-switcher-data "/guides/iphone")))))
  (testing "Current locale is marked active"
    (let [items (locale-switcher-data "/guides/iphone" :fr)]
      (is (true? (:active (first (filter #(= :fr (:locale %)) items))))))))
