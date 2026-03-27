(ns my-jq.core
  (:require [clojure.data.json :as json]
            [clojure.java.io :as io]
            [clojure.pprint :refer [pprint]]))

(defn read-json-file [file-path]
  (with-open [reader (io/reader file-path)]
    (json/read reader :key-fn keyword)))

(defn traverse-json [json-body
                    target]
  "function to traverse json depth first and return all nodes with matching keys"
  (loop [stack [json-body]
      matched []]
      (if (empty? stack)
        matched
        (let [node (peek stack)
              remaining (pop stack)]
          (cond
            (map? node)
            (let [new-stack   (into remaining (for [[k v] node] v))
                  new-matched (into matched   (for [[k v] node
                                                    :when (= (name k) target)] v))]
              (recur new-stack new-matched))

            (sequential? node)
            (recur (into remaining node) matched)

            :else
            (recur remaining matched))))))


(defn -main ([]
  "error when called with no args"
  (println "Usage: <program> <path-to-json-file> <optional: target>"))
  ([file-path]
  "print whole file when called with only file path"
    (let [data (read-json-file file-path)]
    (pprint data))
  )
  ([file-path target]
  "search file for matches whith target"
    (let [data (read-json-file file-path)]
      (pprint (traverse-json data target)) 
  )))
