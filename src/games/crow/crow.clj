^:kindly/hide-code
(ns games.crow.crow
  {:clay {:title          "Flying over Civitas"
          :page-layout    "full"
          :quarto         {:author      [:timothypratley]
                           :description "A bird's-eye flight through the village from my Civitas talk."
                           :abstract    "An interactive 3D exploration of a village built from the ideas and models in my talk on collaboration and code."
                           :date        "2026-11-16"
                           :type        :post
                           :category    :clay
                           :tags        [:clojure :clay :scittle :interactive :community]
                           :image       "crow.png"}}
   :kindly/options {:static true}})

;; This village began as the closing slide of my talk,
;; "The Search for Meaning Through Collaboration and Code."
;; I wanted to see it from a new perspective: flying through it like a bird.

;; In the talk, I argue that code makes ideas concrete,
;; while writing gives them context and helps us share them.
;; I wanted the slides to have simple graphics that evoke civilization.
;; I made the buildings and objects from 3D coordinates,
;; rendered as SVG triangles from an isometric perspective.

;; Now those shapes form a world that we can fly through:

^:kind/hiccup ^:kindly/hide-code
[:div {:class "column-screen"
       :style {:position "relative"}}
 [:canvas#app {:style {:width "100%" :height "100%" :touch-action "none"}}]
 [:div {:style {:position "absolute" :left "1rem" :bottom "1rem"
                :padding "0.5rem" :background "rgba(0,0,0,0.7)" :color "white"
                :pointer-events "none"}}
  "Drag: steer | Shift-drag: look | W: fast (hold) | S: slow | Space: hover | A/D: strafe | Z/C: turn | E/Q: up/down | R: tour"]
 [:div#sky-status {:role "status"
                   :style {:display "none" :position "absolute" :left "1rem" :top "1rem"
                           :padding "0.5rem" :background "rgba(0,0,0,0.7)" :color "white"}}]
 [:script {:src "https://cdn.babylonjs.com/babylon.js"}]
 [:script {:src "https://cdn.jsdelivr.net/npm/scittle-kitchen/dist/dev/scittle.js"}]
 [:script {:src "https://cdn.jsdelivr.net/npm/scittle-kitchen/dist/dev/scittle.cljs-devtools.js"}]
 [:script {:src "/clojure/math.cljs" :type "application/x-scittle"}]
 [:script {:src "/civitas/explorer/geometry.cljc" :type "application/x-scittle"}]
 [:script {:src "/civitas/why/village/color.cljc" :type "application/x-scittle"}]
 [:script {:src "/civitas/models.cljc" :type "application/x-scittle"}]
 [:script {:src "mesh_utils.cljs" :type "application/x-scittle"}]
 [:script {:src "flight.cljs" :type "application/x-scittle"}]
 [:script {:src "crow.cljs" :type "application/x-scittle"}]]

;; > Take control and find your own way through the village.

;; ## Building the village
;;
;; This world reuses the models from the slides.
;; The hexagonal spiral beneath the village are from the talks original slide configuration.
;; Clay makes this page from a Clojure namespace and Markdown comments;
;; Scittle runs the ClojureScript in the browser, and Babylon.js renders the scene.
;;
;; ::: {.callout-tip title="Models as functions"}
;; Instead of importing models from a 3D file or building them in Blender,
;; I write Clojure functions to make them.
;; The functions use geometry and arithmetic to create vertices, faces, and colors.
;; For example, a tree combines a cone for its trunk with a canopy built from rings.
;; These compact models can take parameters, combine with other shapes,
;; and be reused in both the slides and the 3D scene.
;;
;; Here is the fire model.
;; It makes a six-sided base and joins its edges to a point above,
;; forming a simple flame:
;;
;; ```clojure
;; (defn fire-mesh [color]
;;   (let [n 6
;;         bottom-verts (translate-verts (circle-verts 3 n) [0 0 1])
;;         cone-faces (for [i (range n)]
;;                      [i (mod (inc i) n) n])]
;;     {:role     "fire"
;;      :vertices (conj bottom-verts [0 0 10])
;;      :faces    (vec (concat [(vec (range n))] cone-faces))
;;      :colors   (vec (repeat (inc n) color))}))
;; ```
;;
;; See more in [models.cljc](https://github.com/ClojureCivitas/clojurecivitas.github.io/blob/main/src/civitas/models.cljc)
;; :::
;;
;; ## Flying through the village
;;
;; I find flying more interesting than walking through a scene.
;; You can swoop between buildings, climb above the village, and see the whole spiral.
;; Moving is part of the fun.
;; The controls are intended to feel like flight.
;; I hope you'll spend some time trying it, and get the feeling of being a bird.
;;
;; ## The original talk
;;
;; You can explore the [talk slides and commentary](/civitas/why/village/scene.html),
;; or watch the recording:

^:kind/video ^:kindly/hide-code {:youtube-id "XS0NyQ-aePk"}

;; ClojureCivitas is a shared space for ideas, big and small.
;; If you have an idea you'd like to share, you can
;; [contribute a post](https://github.com/ClojureCivitas/clojurecivitas.github.io).
