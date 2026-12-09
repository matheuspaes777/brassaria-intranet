// Cenas 3D da Brassaria (three.js): garrafas, copos e rótulos gerados por código
import * as THREE from 'three';
import { RoomEnvironment } from 'three/addons/environments/RoomEnvironment.js';

export const PRODUTOS = {
    hero: { nome: '780 ANOS', sub: 'EDIÇÃO COMEMORATIVA', vidro: 0x4a2608, rotulo: '#f2b705', tinta: '#1f1a14' },
    pilsen: { nome: 'PILSEN', sub: 'CLÁSSICA', vidro: 0x7a3f0a, rotulo: '#f5e6bd', tinta: '#5a3a05' },
    weiss: { nome: 'WEISS', sub: 'DE TRIGO', vidro: 0xb9740f, rotulo: '#ffffff', tinta: '#1d4e89' },
    ipa: { nome: 'IPA', sub: 'TROPICAL', vidro: 0x1f4d2b, rotulo: '#ff7a3d', tinta: '#2a1206' },
    kombucha: { nome: 'KOMBUCHA', sub: 'ZERO ÁLCOOL', vidro: 0xc4573a, rotulo: '#fdf3ee', tinta: '#8a2f1c', claro: true },
    tonica: { nome: 'TÔNICA', sub: 'BOTÂNICA · ZERO', vidro: 0x9fd6e0, rotulo: '#0f4c5c', tinta: '#ffffff', claro: true },
    cidra: { nome: 'CIDRA', sub: 'DE MAÇÃ', vidro: 0x7ba428, rotulo: '#8f1d1d', tinta: '#fff5d6' },
};

function texturaRotulo(p) {
    const c = document.createElement('canvas');
    c.width = 2048; c.height = 560;
    const g = c.getContext('2d');
    g.fillStyle = p.rotulo; g.fillRect(0, 0, c.width, c.height);
    g.fillStyle = g.strokeStyle = p.tinta;
    g.lineWidth = 8;
    g.strokeRect(724, 24, 600, 512);
    g.textAlign = 'center';
    g.font = '700 46px Georgia, serif';
    g.fillText('BRASSARIA', 1024, 110);
    g.font = '600 30px Georgia, serif';
    g.fillText('INTERNACIONAL · 1246', 1024, 160);
    g.font = '900 112px "Segoe UI", Arial, sans-serif';
    g.fillText(p.nome, 1024, 320, 540);
    g.font = '700 42px "Segoe UI", Arial, sans-serif';
    g.fillText(p.sub, 1024, 400, 540);
    g.font = '600 28px Georgia, serif';
    g.fillText('APRECIE COM CONSCIÊNCIA', 1024, 490);
    const t = new THREE.CanvasTexture(c);
    t.colorSpace = THREE.SRGBColorSpace;
    t.anisotropy = 8;
    return t;
}

const torno = (pontos) => new THREE.LatheGeometry(pontos.map(([r, y]) => new THREE.Vector2(r, y)), 96);

export function garrafa(chave) {
    const p = PRODUTOS[chave];
    const grupo = new THREE.Group();
    const vidro = new THREE.MeshPhysicalMaterial({
        color: p.vidro, roughness: 0.07, metalness: 0.1, clearcoat: 1, clearcoatRoughness: 0.05,
        transparent: !!p.claro, opacity: p.claro ? 0.82 : 1,
    });
    grupo.add(new THREE.Mesh(torno([[0.001, 0], [0.82, 0], [0.98, 0.1], [1, 0.3], [1, 3.2], [0.96, 3.55],
        [0.72, 4.05], [0.45, 4.55], [0.37, 4.95], [0.36, 5.8], [0.43, 5.86], [0.43, 6.02], [0.001, 6.02]]), vidro));
    const rotulo = new THREE.Mesh(
        new THREE.CylinderGeometry(1.012, 1.012, 1.72, 96, 1, true, -Math.PI, Math.PI * 2),
        new THREE.MeshStandardMaterial({ map: texturaRotulo(p), roughness: 0.55 }));
    rotulo.position.y = 1.85;
    const tampa = new THREE.Mesh(
        new THREE.CylinderGeometry(0.46, 0.5, 0.26, 24),
        new THREE.MeshStandardMaterial({ color: 0xd9a520, metalness: 0.9, roughness: 0.28, flatShading: true }));
    tampa.position.y = 6.1;
    grupo.add(rotulo, tampa);
    grupo.traverse((o) => { if (o.isMesh) o.castShadow = true; });
    return grupo;
}

export function copo(corBebida = 0xc27400) {
    const grupo = new THREE.Group();
    const liquido = new THREE.Mesh(torno([[0.001, 0.2], [0.68, 0.2], [0.9, 2.9], [0.001, 2.9]]),
        new THREE.MeshPhysicalMaterial({ color: corBebida, roughness: 0.12, clearcoat: 1, emissive: corBebida, emissiveIntensity: 0.02 }));
    const parede = new THREE.Mesh(torno([[0.001, 0], [0.74, 0], [0.78, 0.2], [1.02, 3.5], [0.97, 3.5], [0.74, 0.22]]),
        new THREE.MeshPhysicalMaterial({ color: 0xffffff, roughness: 0.02, transparent: true, opacity: 0.22, clearcoat: 1, side: THREE.DoubleSide, depthWrite: false }));
    const espuma = new THREE.MeshStandardMaterial({ color: 0xfff6e0, roughness: 0.95 });
    const base = new THREE.Mesh(new THREE.CylinderGeometry(0.95, 0.9, 0.35, 64), espuma);
    base.position.y = 3.05;
    grupo.add(liquido, parede, base);
    for (let i = 0; i < 46; i++) {
        const bolha = new THREE.Mesh(new THREE.SphereGeometry(0.16 + (i % 5) * 0.035, 16, 12), espuma);
        const a = i * 2.4, r = 0.78 * Math.sqrt(i / 46);
        bolha.position.set(Math.cos(a) * r, 3.22 + (1 - r) * 0.22, Math.sin(a) * r);
        grupo.add(bolha);
    }
    grupo.traverse((o) => { if (o.isMesh) o.castShadow = true; });
    return grupo;
}

export function criarPalco(largura, altura) {
    const renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true, preserveDrawingBuffer: true });
    renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
    renderer.setSize(largura, altura);
    renderer.toneMapping = THREE.ACESFilmicToneMapping;
    renderer.shadowMap.enabled = true;
    renderer.shadowMap.type = THREE.PCFSoftShadowMap;
    const cena = new THREE.Scene();
    cena.environment = new THREE.PMREMGenerator(renderer).fromScene(new RoomEnvironment(), 0.04).texture;
    cena.environmentIntensity = 0.75;
    const luz = new THREE.DirectionalLight(0xfff2d6, 2.2);
    luz.position.set(5, 11, 7);
    luz.castShadow = true;
    luz.shadow.mapSize.set(1024, 1024);
    Object.assign(luz.shadow.camera, { left: -25, right: 25, top: 25, bottom: -25, far: 80 });
    const contra = new THREE.DirectionalLight(0xffc247, 1.6);
    contra.position.set(-7, 5, -5);
    const chao = new THREE.Mesh(new THREE.PlaneGeometry(60, 60), new THREE.ShadowMaterial({ opacity: 0.3 }));
    chao.rotation.x = -Math.PI / 2;
    chao.receiveShadow = true;
    cena.add(luz, contra, chao);
    const camera = new THREE.PerspectiveCamera(30, largura / altura, 0.1, 100);
    return { renderer, cena, camera };
}

export function animarHero(el) {
    const { renderer, cena, camera } = criarPalco(el.clientWidth, el.clientHeight);
    camera.position.set(0, 4.6, 15);
    camera.lookAt(0, 3.1, 0);
    const principal = garrafa('hero');
    const bebida = copo();
    bebida.scale.setScalar(0.8);
    bebida.position.set(2.1, 0, 0.9);
    principal.position.x = -0.6;
    cena.add(principal, bebida);
    el.replaceChildren(renderer.domElement);

    const parado = matchMedia('(prefers-reduced-motion: reduce)').matches;
    let arrastando = null, giro = 0, inicio = 0;
    el.addEventListener('pointerdown', (e) => { arrastando = e.clientX; el.setPointerCapture(e.pointerId); });
    el.addEventListener('pointerup', () => (arrastando = null));
    el.addEventListener('pointercancel', () => (arrastando = null));
    el.addEventListener('pointermove', (e) => {
        if (arrastando === null) return;
        giro += (e.clientX - arrastando) * 0.01;
        arrastando = e.clientX;
    });
    new ResizeObserver(() => {
        camera.aspect = el.clientWidth / el.clientHeight;
        camera.updateProjectionMatrix();
        renderer.setSize(el.clientWidth, el.clientHeight);
    }).observe(el);
    renderer.setAnimationLoop((t) => {
        inicio ||= t;
        // balança em vez de girar 360°, para o rótulo continuar legível
        principal.rotation.y = giro + (parado ? 0 : Math.sin((t - inicio) / 1400) * 0.55);
        renderer.render(cena, camera);
    });
}