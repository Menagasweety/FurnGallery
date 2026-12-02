// 3D Product Viewer using Three.js
let scene, camera, renderer, controls, model;
let isInitialized = false;

// Tab switching functions
function show2DView() {
    const view2D = document.getElementById('view2D');
    const view3D = document.getElementById('view3D');
    const tabs = document.querySelectorAll('.viewer-tab');
    
    if (view2D) view2D.style.display = 'block';
    if (view3D) view3D.style.display = 'none';
    if (tabs.length > 0) {
        tabs[0].classList.add('active');
        if (tabs.length > 1) tabs[1].classList.remove('active');
    }
}

function show3DView() {
    const view2D = document.getElementById('view2D');
    const view3D = document.getElementById('view3D');
    const tabs = document.querySelectorAll('.viewer-tab');
    
    if (view2D) view2D.style.display = 'none';
    if (view3D) {
        view3D.style.display = 'block';
        
        // Initialize 3D viewer if not already done
        if (!isInitialized) {
            init3DViewer();
        }
    }
    
    if (tabs.length > 0) {
        tabs[0].classList.remove('active');
        if (tabs.length > 1) tabs[1].classList.add('active');
    }
}

function init3DViewer() {
    if (isInitialized) return;
    
    const container = document.getElementById('view3D');
    if (!container) {
        console.error('3D container not found!');
        return;
    }
    
    // Get model URL from data attribute
    const modelUrl = container.getAttribute('data-model-url');
    if (!modelUrl) {
        console.error('No model URL found!');
        showError('No 3D model available');
        return;
    }
    
    console.log('Initializing 3D viewer with model:', modelUrl);
    
    // Load Three.js dynamically if not already loaded
    if (typeof THREE === 'undefined') {
        loadThreeJS(modelUrl);
        return;
    }
    
    initializeScene(container, modelUrl);
}

function initializeScene(container, modelUrl) {
    // Scene setup
    scene = new THREE.Scene();
	// Scene setup - change from dark blue to light gray
	scene.background = new THREE.Color(0xeeeeee); // Light gray background
    
    // Camera setup
    const aspect = container.clientWidth / container.clientHeight;
    camera = new THREE.PerspectiveCamera(45, aspect, 0.1, 1000);
    camera.position.set(5, 2, 8);
    
    // Renderer setup
    renderer = new THREE.WebGLRenderer({ antialias: true, alpha: false });
    renderer.setSize(container.clientWidth, container.clientHeight);
    renderer.shadowMap.enabled = true;
    renderer.shadowMap.type = THREE.PCFSoftShadowMap;
    renderer.setPixelRatio(window.devicePixelRatio);
    container.innerHTML = ''; // Clear container
    container.appendChild(renderer.domElement);
    
    // Controls setup
    controls = new THREE.OrbitControls(camera, renderer.domElement);
    controls.enableDamping = true;
    controls.dampingFactor = 0.05;
    controls.autoRotate = true;
    controls.autoRotateSpeed = 2.0;
    controls.enableZoom = true;
    controls.maxPolarAngle = Math.PI / 2;
    
    // Lighting setup
    setupLights();
    
    // Grid helper
    const gridHelper = new THREE.GridHelper(20, 20, 0x888888, 0x444444);
    gridHelper.position.y = -0.01;
    scene.add(gridHelper);
    
    // Load model
    loadModel(modelUrl);
    
    // Start animation
    animate();
    
    // Handle window resize
    window.addEventListener('resize', onWindowResize, false);
    
    isInitialized = true;
}

function setupLights() {
    // Ambient light - increased intensity for better base illumination
    const ambientLight = new THREE.AmbientLight(0xffffff, 0.8); // Increased from 0x404060 to white with 0.8 intensity
    scene.add(ambientLight);
    
    // Main directional light (simulating sun) - repositioned and brightened
    const dirLight = new THREE.DirectionalLight(0xffffff, 1.5);
    dirLight.position.set(5, 10, 7);
    dirLight.castShadow = true;
    dirLight.receiveShadow = true;
    dirLight.shadow.mapSize.width = 1024;
    dirLight.shadow.mapSize.height = 1024;
    const d = 10;
    dirLight.shadow.camera.left = -d;
    dirLight.shadow.camera.right = d;
    dirLight.shadow.camera.top = d;
    dirLight.shadow.camera.bottom = -d;
    dirLight.shadow.camera.near = 1;
    dirLight.shadow.camera.far = 15;
    scene.add(dirLight);
    
    // Add a second directional light from opposite side
    const dirLight2 = new THREE.DirectionalLight(0xffeedd, 0.8);
    dirLight2.position.set(-5, 3, -5);
    scene.add(dirLight2);
    
    // Fill lights - increased intensity and changed colors for better material visibility
    const fillLight1 = new THREE.PointLight(0x4466ff, 0.8);
    fillLight1.position.set(-3, 4, 4);
    scene.add(fillLight1);
    
    const fillLight2 = new THREE.PointLight(0xff8844, 0.6);
    fillLight2.position.set(4, 3, -3);
    scene.add(fillLight2);
    
    // Add a back light
    const backLight = new THREE.PointLight(0x88aaff, 0.5);
    backLight.position.set(0, 2, -8);
    scene.add(backLight);
    
    // Add a top light
    const topLight = new THREE.PointLight(0xffffff, 0.5);
    topLight.position.set(0, 8, 0);
    scene.add(topLight);
    
    // Optional: Add a subtle hemisphere light for natural environment lighting
    const hemiLight = new THREE.HemisphereLight(0xffffff, 0x444444, 0.6);
    scene.add(hemiLight);
}

function loadModel(modelUrl) {
    const loader = new THREE.GLTFLoader();
    
    // Show loading indicator
    showLoadingIndicator();
    
    loader.load(
        modelUrl,
        (gltf) => {
            model = gltf.scene;
            
            // Enable shadows for all meshes
            model.traverse((node) => {
                if (node.isMesh) {
                    node.castShadow = true;
                    node.receiveShadow = true;
                }
            });
            
            // Center and scale model
            centerAndScaleModel(model);
            
            scene.add(model);
            hideLoadingIndicator();
        },
        (progress) => {
            // Loading progress
            const percent = (progress.loaded / progress.total * 100);
            updateLoadingProgress(percent);
        },
        (error) => {
            console.error('Error loading 3D model:', error);
            hideLoadingIndicator();
            showError('Failed to load 3D model');
        }
    );
}

function centerAndScaleModel(model) {
    const box = new THREE.Box3().setFromObject(model);
    const center = box.getCenter(new THREE.Vector3());
    const size = box.getSize(new THREE.Vector3());
    
    const maxDim = Math.max(size.x, size.y, size.z);
    const scale = 3 / maxDim;
    
    model.position.sub(center);
    model.position.y += size.y * scale / 2;
    model.scale.setScalar(scale);
    
    // Adjust camera based on model size
    if (camera) {
        camera.position.set(size.x * 1.5, size.y, size.z * 1.5);
        if (controls) {
            controls.target.set(0, size.y / 2, 0);
            controls.update();
        }
    }
}

function animate() {
    requestAnimationFrame(animate);
    
    if (controls) {
        controls.update();
    }
    
    if (renderer && scene && camera) {
        renderer.render(scene, camera);
    }
}

function onWindowResize() {
    const container = document.getElementById('view3D');
    if (!container || !camera || !renderer) return;
    
    camera.aspect = container.clientWidth / container.clientHeight;
    camera.updateProjectionMatrix();
    renderer.setSize(container.clientWidth, container.clientHeight);
}

function showLoadingIndicator() {
    const container = document.getElementById('view3D');
    if (!container) return;
    
    const loader = document.createElement('div');
    loader.className = 'model-loader';
    loader.innerHTML = '<div class="spinner"></div><p>Loading 3D Model...</p>';
    loader.style.cssText = `
        position: absolute;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        text-align: center;
        color: white;
        z-index: 100;
    `;
    container.appendChild(loader);
}

function updateLoadingProgress(percent) {
    const loader = document.querySelector('.model-loader p');
    if (loader) {
        loader.textContent = `Loading 3D Model... ${Math.round(percent)}%`;
    }
}

function hideLoadingIndicator() {
    const loader = document.querySelector('.model-loader');
    if (loader) {
        loader.remove();
    }
}

function showError(message) {
    const container = document.getElementById('view3D');
    if (!container) return;
    
    const error = document.createElement('div');
    error.className = 'model-error';
    error.innerHTML = `<i class="fas fa-exclamation-triangle"></i><p>${message}</p>`;
    error.style.cssText = `
        position: absolute;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        text-align: center;
        color: #e74c3c;
        background: rgba(0,0,0,0.8);
        padding: 20px;
        border-radius: 10px;
        z-index: 100;
    `;
    container.appendChild(error);
    
    setTimeout(() => {
        error.remove();
    }, 3000);
}

function loadThreeJS(modelUrl) {
    // Load Three.js core
    const script = document.createElement('script');
    script.src = 'https://cdnjs.cloudflare.com/ajax/libs/three.js/r128/three.min.js';
    script.onload = () => loadOrbitControls(modelUrl);
    document.head.appendChild(script);
}

function loadOrbitControls(modelUrl) {
    const script = document.createElement('script');
    script.src = 'https://cdn.jsdelivr.net/npm/three@0.128.0/examples/js/controls/OrbitControls.js';
    script.onload = () => loadGLTFLoader(modelUrl);
    document.head.appendChild(script);
}

function loadGLTFLoader(modelUrl) {
    const script = document.createElement('script');
    script.src = 'https://cdn.jsdelivr.net/npm/three@0.128.0/examples/js/loaders/GLTFLoader.js';
    script.onload = () => {
        const container = document.getElementById('view3D');
        if (container) {
            initializeScene(container, modelUrl);
        }
    };
    document.head.appendChild(script);
}

// Initialize when page loads
document.addEventListener('DOMContentLoaded', function() {
    // Check if we're on product detail page with 3D model
    const hash = window.location.hash;
    if (hash === '#3d-view') {
        setTimeout(show3DView, 500);
    }
});