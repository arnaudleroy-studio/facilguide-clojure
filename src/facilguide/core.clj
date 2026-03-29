(ns facilguide.core
  "Multi-language routing and locale utilities for Facil.guide.
   Provides locale detection, localized URL path construction,
   hreflang tag generation, and a locale registry for internationalized
   senior-friendly technology guides."
  (:require [clojure.string :as str]))

(def locales
  "Map of supported locales with display name, native name, and hreflang code."
  {:en {:code "en" :name "English"    :native "English"    :prefix nil}
   :es {:code "es" :name "Spanish"    :native "Espanol"    :prefix "/es"}
   :fr {:code "fr" :name "French"     :native "Francais"   :prefix "/fr"}
   :pt {:code "pt" :name "Portuguese" :native "Portugues"  :prefix "/pt"}
   :it {:code "it" :name "Italian"    :native "Italiano"   :prefix "/it"}})

(def supported-codes
  "Set of supported locale codes for fast lookup."
  (into #{} (map (comp :code val) locales)))

(defn detect-locale
  "Detect the locale from a URL path by checking for a language prefix.
   Returns the locale keyword if found, or :en as the default.

   (detect-locale \"/es/guia/iphone\")
   ;; => :es

   (detect-locale \"/guides/setup\")
   ;; => :en"
  [path]
  (let [segments (str/split path #"/")
        first-seg (get segments 1 "")]
    (if (contains? supported-codes first-seg)
      (keyword first-seg)
      :en)))

(defn localized-path
  "Build a localized URL path for a given locale and base path.
   English paths have no prefix. Other locales get their prefix prepended.
   Handles leading slashes correctly.

   (localized-path :es \"/guides/iphone\")
   ;; => \"/es/guides/iphone\"

   (localized-path :en \"/guides/iphone\")
   ;; => \"/guides/iphone\""
  [locale base-path]
  (let [{:keys [prefix]} (get locales locale (get locales :en))
        clean-path (if (str/starts-with? base-path "/") base-path (str "/" base-path))]
    (if prefix
      (str prefix clean-path)
      clean-path)))

(defn hreflang-tags
  "Generate a sequence of hreflang link tag maps for a given base path.
   Produces one entry per supported locale plus an x-default for English.
   Suitable for rendering into HTML head elements.

   (hreflang-tags \"/guides/iphone\")
   ;; => ({:rel \"alternate\" :hreflang \"en\" :href \"/guides/iphone\"}
   ;;     {:rel \"alternate\" :hreflang \"es\" :href \"/es/guides/iphone\"}
   ;;     ...
   ;;     {:rel \"alternate\" :hreflang \"x-default\" :href \"/guides/iphone\"})"
  [base-path]
  (let [locale-tags (->> (keys locales)
                         (map (fn [loc]
                                {:rel      "alternate"
                                 :hreflang (:code (get locales loc))
                                 :href     (localized-path loc base-path)})))]
    (conj (vec locale-tags)
          {:rel "alternate" :hreflang "x-default" :href (localized-path :en base-path)})))

(defn locale-switcher-data
  "Generate data for a language switcher UI component.
   Returns a sequence of maps with locale info and the localized URL.

   (locale-switcher-data \"/guides/iphone\")
   ;; => ({:locale :en :name \"English\" :native \"English\" :href \"/guides/iphone\" :active false}
   ;;     {:locale :es :name \"Spanish\" :native \"Espanol\" :href \"/es/guides/iphone\" :active false}
   ;;     ...)"
  ([base-path]
   (locale-switcher-data base-path :en))
  ([base-path current-locale]
   (->> locales
        (map (fn [[loc {:keys [name native]}]]
               {:locale  loc
                :name    name
                :native  native
                :href    (localized-path loc base-path)
                :active  (= loc current-locale)})))))
