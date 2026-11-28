(ns games.crow.crow
  (:require [civitas.explorer.geometry :as geometry]
            [civitas.models :as models]
            [civitas.why.village.color :as color]
            [games.crow.flight :as flight]
            [games.crow.mesh-utils :as mesh-utils]))

(defonce engine (atom nil))
(defonce scene (atom nil))
(defonce camera (atom nil))

(defn resize! []
  (when @engine
    (.resize @engine)))

(defn place! [scene name data x y height]
  ;; Invert the slide's isometric projection to preserve its SVG translations.
  (let [sx (+ x 7)
        sy (+ y 3)
        dx (/ sx (js/Math.cos (/ js/Math.PI 6)))
        mesh (mesh-utils/create-mesh-from-data name data scene)]
    (set! (.. mesh -position -x) (/ (+ dx (* 2 sy)) 2))
    (set! (.. mesh -position -z) (/ (- (* 2 sy) dx) 2))
    (set! (.. mesh -position -y) height)
    mesh))

(defn create-forest! [scene centers]
  (when (seq centers)
    (let [conifer (mesh-utils/create-mesh-from-data
                    "conifer" (models/tree-data (models/cone-data 4 3 8 (:dgreen models/col))) scene)
          broadleaf (mesh-utils/create-mesh-from-data
                      "broadleaf" (models/tree-data (models/rounded-canopy-data 3.5 3 (:lgreen models/col))) scene)
          bush (mesh-utils/create-mesh-from-data
                 "bush" (models/rounded-canopy-data 2 0 (:dgreen models/col)) scene)
          trees [[-30 -22] [-16 -26] [-2 -22] [13 -26] [28 -20]
                 [-27 -8] [-11 -11] [4 -8] [18 -9] [31 -5]
                 [-30 8] [-15 5] [0 9] [16 5] [29 9]
                 [-26 22] [-12 25] [3 21] [18 25] [30 20]]
          bushes [[-21 -16] [7 -16] [21 -16] [-7 0]
                  [21 0] [-21 16] [7 16] [21 16]]]
      (doseq [[i [x z]] (map-indexed vector
                                      (for [[center-x center-z] centers
                                            [x z] trees]
                                        [(+ center-x x) (+ center-z z)]))]
        (let [source (if (even? i) conifer broadleaf)
              mesh (if (< i 2) source (.createInstance source (str "tree-" i)))
              scale (nth [0.9 1.1 0.8 1.05 0.95] (mod (+ i (quot i 5)) 5))]
          (set! (.-position mesh) (js/BABYLON.Vector3. x 0.001 z))
          (set! (.-scaling mesh) (js/BABYLON.Vector3. scale scale scale))
          (set! (.. mesh -rotation -y) (* i 0.7))))
      (doseq [[i [x z]] (map-indexed vector
                                      (for [[center-x center-z] centers
                                            [x z] bushes]
                                        [(+ center-x x) (+ center-z z)]))]
        (let [mesh (if (zero? i) bush (.createInstance bush (str "bush-" i)))]
          (set! (.-position mesh) (js/BABYLON.Vector3. x 0.001 z))
          (set! (.. mesh -rotation -y) (* i 0.8)))))))

(defn create-slide-tiles! [scene]
  (let [colors (vec (concat (repeat 4 (color/palette 1))
                            (repeat 3 (color/palette 11))
                            (repeat 8 (:dgreen models/col))
                            (repeat 6 (color/palette 3))
                            (repeat 8 (color/palette 0))
                            (repeat 8 (:lgreen models/col))
                            (repeat 9 (color/palette 4))
                            (repeat 7 (color/palette 12))
                            (repeat 8 (:lblue models/col))
                            (repeat 3 (:ddblue models/col))
                            (repeat 3 "#171742")
                            [(:dgreen models/col)]))
        centers (mapv (fn [[x y]] [(* 50 x) (* 50 y)])
                      (take (count colors) (geometry/spiral 100)))
        corners (geometry/hex 48)
        tiles (mapv (fn [[x y]]
                      (into [[x y 0.001]]
                            (map (fn [[dx dy]] [(+ x dx) (+ y dy) 0.001])
                                 corners)))
                    centers)
        vertices (vec (mapcat identity tiles))
        faces (vec (mapcat (fn [i]
                             (let [center (* i 7)]
                               (for [corner (range 6)]
                                 [center (+ center 1 corner) (+ center 1 (mod (inc corner) 6))])))
                           (range (count tiles))))
        vertex-colors (mapcat #(repeat 7 %) colors)
        lines (into-array
                (map (fn [tile]
                       (let [corners (subvec tile 1)]
                         (into-array
                           (map (fn [[x y height]] (js/BABYLON.Vector3. x (+ height 0.01) y))
                                (conj corners (first corners))))))
                     tiles))
        outlines (js/BABYLON.MeshBuilder.CreateLineSystem.
                   "slide-outlines" #js {:lines lines} scene)]
    (mesh-utils/create-indexed-mesh-from-data "slide-tiles"
                                              {:vertices vertices :faces faces :colors vertex-colors}
                                              scene)
    (set! (.-color outlines) (js/BABYLON.Color3. 0 0 0))
    (set! (.-isPickable outlines) false)
    (keep (fn [[center tile-color]]
            (when (= tile-color (:dgreen models/col)) center))
          (map vector centers colors))))

(defn create-village! [scene]
  (let [col models/col]
    (place! scene "pool-wall" (models/cylinder-data 10 1 4 (:sstone col)) 0 0 0)
    (place! scene "pool" (models/circle-mesh 10 4 (:ddblue col) "pool") 0 0 1.01)
    (let [length -44
          width 3
          height 6
          aqueduct (place! scene "aqueduct" (models/aqueduct-mesh length width height 2 4) 0 0 0)
          waterfall (place! scene "aqueduct-waterfall"
                            (models/aqueduct-waterfall-mesh width 1.01 height (:lblue col))
                            0 0 0)]
      (doseq [mesh [aqueduct waterfall]]
        (set! (.. mesh -position -z) (- (.. mesh -position -z) (/ width 2))))
      (doseq [i (range 1 4)]
        (let [section (.createInstance aqueduct (str "aqueduct-" i))]
          (.copyFrom (.-position section) (.-position aqueduct))
          (set! (.. section -position -x) (+ (.. aqueduct -position -x) (* i length))))))
    (doseq [[name x y w d] [["house-1" -45 -10 4 2]
                             ["house-2" -35 -10 5 2]
                             ["house-3" -40 -5 4 3]
                             ["house-4" -50 -5 4 3]]]
      (place! scene name (models/house-mesh w d 2 0.5) x y 0))
    (place! scene "temple-platform"
            (models/oblong-mesh 0 0 0 15 15 1 (:sstone col) "platform") -25 15 0)
    (place! scene "temple-base"
            (models/oblong-mesh 0 0 0 10 8 1 (:sstone col) "base") -25 15 1)
    (doseq [[x y] [[-4 -3] [4 -3] [1.33 -3] [-1.33 -3]
                   [4 0] [4 3] [1.33 3] [-1.33 3] [-4 3] [-4 0]]]
      (place! scene (str "temple-pillar-" x "-" y)
              (models/oblong-mesh x y 1 0.5 0.5 4 (:swhite col) "pillar") -25 15 1))
    (place! scene "temple-roof"
            (models/roof-mesh 0 0 5 10 8 2 (:swhite col) "pediment") -25 15 1)
    (place! scene "granary" (models/granary-mesh 3 3 1 6) 0 -25 0)
    (place! scene "obelisk-plaza"
            (models/circle-mesh 10 6 "#d9d9d9" "circle") 22 -10 0.01)
    (place! scene "obelisk" (models/obelisk-data 2 12 2 4) 22 -10 0)
    (place! scene "cart" (models/cart-data) 10 20 0.001)
    (place! scene "colosseum"
            (update (models/colosseum-mesh 10 8 10) :colors
                    (fn [colors]
                      (mapv #(if (= % "url(#cobble)") "#d9d9d9" %) colors)))
            50 20 0.01)
    (doseq [mesh [(place! scene "fire-log-1"
                          (models/oblong-mesh 0 0 0 1 11 1 "#AFA050" "log") 0 30 0)
                  (place! scene "fire-log-2"
                          (models/oblong-mesh 0 0 0 11 1 1 "#AFA050" "log") 0 30 0)
                  (place! scene "fire" (models/fire-mesh "#FF8080") 0 30 0)]]
      (set! (.-scaling mesh) (js/BABYLON.Vector3. 0.3 0.3 0.3)))))

(defn setup-skybox! [scene]
  (let [skybox (js/BABYLON.MeshBuilder.CreateBox. "skybox" #js {:size 8000} scene)
        material (js/BABYLON.StandardMaterial. "skyboxMat" scene)
        status (.getElementById js/document "sky-status")]
    (set! (.-backFaceCulling material) false)
    (set! (.-disableLighting material) true)
    (set! (.-infiniteDistance skybox) true)
    (set! (.-isPickable skybox) false)
    (set! (.-material skybox) material)
    (.setEnabled skybox false)
    (let [texture (js/BABYLON.HDRCubeTexture.
                    "https://dl.polyhaven.org/file/ph-assets/HDRIs/hdr/1k/golden_gate_hills_1k.hdr"
                    scene 512 false false true false
                    (fn [] (.setEnabled skybox true))
                    (fn [message exception]
                      (.error js/console "Failed to load Golden Gate Hills sky:" message exception)
                      (set! (.-textContent status) "Could not load sky.")
                      (set! (.. status -style -display) "block")))]
      (set! (.-coordinatesMode texture) js/BABYLON.Texture.SKYBOX_MODE)
      (set! (.-reflectionTexture material) texture))))

(defn init! []
  (let [canvas (.getElementById js/document "app")
        engine-obj (js/BABYLON.Engine. canvas true)
        scene-obj (js/BABYLON.Scene. engine-obj)]

    ;; Scene setup
    (set! (.. scene-obj -clearColor) (js/BABYLON.Color3. 0.53 0.73 0.82))
    (set! (.. scene-obj -collisionsEnabled) true)

    (reset! camera (flight/start! canvas scene-obj engine-obj))

    (setup-skybox! scene-obj)

    ;; Floor
    (let [ground (js/BABYLON.MeshBuilder.CreateGround.
                  "ground"
                  #js {:width 2000 :height 2000}
                  scene-obj)
          material (js/BABYLON.StandardMaterial. "groundMat" scene-obj)]
      (set! (.. ground -position -y) -0.05)
      (set! (.-diffuseColor material) (mesh-utils/hex-color->babylon (:dgreen models/col)))
      (set! (.-specularColor material) (js/BABYLON.Color3. 0 0 0))
      (set! (.. ground -material) material))

    (create-forest! scene-obj (create-slide-tiles! scene-obj))
    (create-village! scene-obj)

    ;; Lighting
    (let [light1 (js/BABYLON.HemisphericLight. "light1" (js/BABYLON.Vector3. 0 1 0) scene-obj)]
      (set! (.. light1 -intensity) 0.5))
    (let [light2 (js/BABYLON.DirectionalLight. "light2" (js/BABYLON.Vector3. -1 2 -1) scene-obj)]
      (set! (.. light2 -intensity) 0.5))
    (let [light3 (js/BABYLON.PointLight. "light3" (js/BABYLON.Vector3. 0 50 0) scene-obj)]
      (set! (.. light3 -intensity) 0.5))

    ;; Save references
    (reset! engine engine-obj)
    (reset! scene scene-obj)

    ;; Resize handling
    (.addEventListener js/window "resize" resize!)

    ;; Render loop
    (.runRenderLoop engine-obj
                    (fn []
                      (.render scene-obj)))))

;; Auto-start when script loads
(init!)
