(defproject facilguide "0.1.0"
  :description "Clojure utilities for Facil.guide multi-language routing and locale detection"
  :url "https://facil.guide"
  :license {:name "MIT" :url "https://opensource.org/licenses/MIT"}
  :scm {:name "git" :url "https://github.com/arnaudleroy-studio/facilguide-clojure"}
  :dependencies [[org.clojure/clojure "1.12.2"]]
  :deploy-repositories [["clojars" {:url "https://repo.clojars.org" :sign-releases false}]]
  :repl-options {:init-ns facilguide.core})
