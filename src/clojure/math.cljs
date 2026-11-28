(ns clojure.math)

(def PI js/Math.PI)
(def E js/Math.E)

(defn sin [x] (js/Math.sin x))
(defn cos [x] (js/Math.cos x))
(defn tan [x] (js/Math.tan x))
(defn asin [x] (js/Math.asin x))
(defn acos [x] (js/Math.acos x))
(defn atan [x] (js/Math.atan x))
(defn atan2 [y x] (js/Math.atan2 y x))

(defn sqrt [x] (js/Math.sqrt x))
(defn pow [x y] (js/Math.pow x y))
(defn exp [x] (js/Math.exp x))
(defn log [x] (js/Math.log x))
(defn log10 [x] (js/Math.log10 x))

(defn abs [x] (js/Math.abs x))
(defn floor [x] (js/Math.floor x))
(defn ceil [x] (js/Math.ceil x))
(defn round [x] (js/Math.round x))

(defn min [& args] (apply js/Math.min args))
(defn max [& args] (apply js/Math.max args))

(defn random [] (js/Math.random))
