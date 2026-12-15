import { useEffect, useState } from 'react'
import './App.css'

type Usuario = {nombre:string, rol:string}
type Curso = {id:number, nombre:string, cupo:number, ocupados:number}
const etiquetas = {
  codigo:'Código', estudianteNombre:'Nombre del estudiante', cedula:'Cédula',
  fechaInscripcion:'Fecha de inscripción', cursoId:'Curso', valor:'Valor (USD)', estado:'Estado'
}
type Campo = keyof typeof etiquetas
type Datos = Record<Campo,string>
type Fila = Omit<Datos,'cursoId'|'valor'> & {id:number,cursoId:number,cursoNombre:string,valor:number}
const campos = Object.keys(etiquetas) as Campo[]
const marca = <div className="marca"><img src="/logo.png" alt=""/>Compás</div>

function validar(d:Datos) {
  const errores:Partial<Datos> = {}
  if (!/^INS-[0-9]{4}$/.test(d.codigo)) errores.codigo='Usa el formato INS-0001'
  if (d.estudianteNombre.trim().length<2 || d.estudianteNombre.trim().length>100)
    errores.estudianteNombre='Escribe entre 2 y 100 caracteres'
  if (!/^[0-9]{10}$/.test(d.cedula)) errores.cedula='Escribe 10 dígitos'
  if (!d.fechaInscripcion) errores.fechaInscripcion='Selecciona una fecha'
  if (!d.cursoId) errores.cursoId='Selecciona un curso'
  if (!/^[0-9]{1,8}([.][0-9]{1,2})?$/.test(d.valor)) errores.valor='Desde 0 hasta 99999999.99'
  if (!['ACTIVA','RETIRADA'].includes(d.estado)) errores.estado='Selecciona un estado'
  return errores
}

export default function App() {
  const [usuario,setUsuario]=useState<Usuario|null>(null)
  const [filas,setFilas]=useState<Fila[]>([])
  const [cursos,setCursos]=useState<Curso[]>([])
  const [datos,setDatos]=useState<Datos|null>(null)
  const [id,setId]=useState<number>()
  const [error,setError]=useState('')
  const [remotos,setRemotos]=useState<Partial<Datos>>({})
  const [busqueda,buscar]=useState('')
  const [filtro,filtrar]=useState('')
  const [ocupado,esperar]=useState(false)
  const [mensaje,avisar]=useState('')
  const errores = datos ? {...validar(datos),...remotos} : {}

  // La cookie de sesión viaja por el proxy local.
  async function api(ruta:string,method='GET',body?:unknown) {
    const r=await fetch('/api/v1/'+ruta,{method,body:JSON.stringify(body),
      headers:{'Content-Type':'application/json','X-Restaurante-Request':'1'}})
    if (r.status===204) return
    const json=await r.json().catch(()=>null)
    if (r.status===401) {setUsuario(null);setDatos(null);setFilas([]);setCursos([])}
    if (!r.ok) {
      setRemotos(json?.campos || {})
      throw new Error(json?.error || 'El servidor no responde')
    }
    return json
  }
  async function cargar() {
    const [lista,oferta]=await Promise.all([api('inscripciones'),api('cursos')])
    setFilas(lista);setCursos(oferta)
  }
  async function ejecutar(accion:()=>Promise<void>) {
    esperar(true);setError('');avisar('')
    try {await accion()} catch(e) {setError(e instanceof Error ? e.message : 'Error de conexión')}
    finally {esperar(false)}
  }
  useEffect(()=>{
    history.replaceState(null,'','/inscripciones')
    // Recupera la sesión al recargar la ruta.
    const control = new AbortController()
    fetch('/api/v1/auth/me', {signal: control.signal})
      .then(async r=>{
        if (r.ok) {
          const actual = await r.json()
          if (!control.signal.aborted) {
            setUsuario(actual)
            await ejecutar(cargar)
          }
        }
      })
      .catch(()=>{if (!control.signal.aborted) setError('No se pudo conectar al servidor')})
    return ()=>control.abort()
  },[])

  if (!usuario) return <main className="login">
    <div className="poster"/>
    <form onSubmit={e=>{
      e.preventDefault()
      const credenciales=Object.fromEntries(new FormData(e.currentTarget))
      void ejecutar(async()=>{setUsuario(await api('auth/login','POST',credenciales));await cargar()})
    }}>
      {marca}<small>ACADEMIA DE MÚSICA</small>
      <h1>Iniciar sesión</h1>
      <label>Usuario<input name="username" required autoComplete="username"/></label>
      <label>Contraseña<input name="password" type="password" required autoComplete="current-password"/></label>
      {error && <p role="alert">{error}</p>}
      <button disabled={ocupado}>Ingresar →</button>
    </form>
  </main>

  function abrir(f?:Fila) {
    setId(f?.id);setError('');avisar('');setRemotos({})
    // Conserva los ceros iniciales de la cédula.
    setDatos(f ? Object.fromEntries(campos.map(k=>[k,String(f[k])])) as Datos :
      {codigo:'',estudianteNombre:'',cedula:'',fechaInscripcion:new Date().toLocaleDateString('sv-SE'),
       cursoId:'',valor:'',estado:'ACTIVA'})
  }
  const visibles=filas.filter(f=>(!filtro || f.estado===filtro) &&
    [f.estudianteNombre,f.cedula,f.codigo,f.cursoNombre].join(' ').toLowerCase().includes(busqueda.trim().toLowerCase()))
  return <>
    <header>{marca}<span>{usuario.nombre} · {usuario.rol}</span>
      <button className="simple" onClick={()=>ejecutar(async()=>{
        await api('auth/logout','POST');setUsuario(null);setFilas([]);setCursos([]);buscar('');filtrar('')
      })}>Salir ↗</button>
    </header>
    <main className="panel">
      <section className="portada"><div><small>ACADEMIA DE MÚSICA</small>
        <h1>Inscripciones</h1>
        <button disabled={ocupado} onClick={()=>abrir()}>＋ Nueva inscripción</button></div>
        <div className="poster"/>
      </section>
      <section className="cursos">{cursos.map(c=><article key={c.id}>
        <strong>{c.nombre}</strong>
        <progress max={c.cupo} value={c.ocupados} aria-label={c.nombre}/>
        {c.ocupados===c.cupo?'Cupo completo':(c.cupo-c.ocupados)+' de '+c.cupo+' libres'}
      </article>)}</section>
      <div className="barra">
        <input type="search" placeholder="Buscar estudiante, cédula, código o curso" aria-label="Buscar" value={busqueda} onChange={e=>buscar(e.target.value)}/>
        <select aria-label="Estado" value={filtro} onChange={e=>filtrar(e.target.value)}>
          <option value="">Todos los estados</option><option value="ACTIVA">Activas</option><option value="RETIRADA">Retiradas</option>
        </select>
        <button className="simple" disabled={ocupado} onClick={()=>ejecutar(cargar)}>Actualizar</button>
      </div>
      {!datos && error && <p role="alert">{error}</p>}
      {mensaje && <p role="status">{mensaje}</p>}
      <div className="tabla"><table><thead><tr>
        {['Código','Estudiante','Curso','Fecha','Valor','Estado','Acciones'].map(t=><th key={t}>{t}</th>)}
      </tr></thead><tbody>{visibles.map(f=><tr key={f.id}>
        <td>{f.codigo}</td><td><b>{f.estudianteNombre}</b><br/>{f.cedula}</td>
        <td>{f.cursoNombre}</td><td>{f.fechaInscripcion}</td><td>${f.valor.toFixed(2)}</td>
        <td><span className={f.estado}>{f.estado}</span></td>
        <td><button className="simple" disabled={ocupado} onClick={()=>ejecutar(async()=>abrir(await api('inscripciones/'+f.id)))}>Editar</button>
        {usuario.rol==='ADMIN' && <button className="simple borrar" disabled={ocupado} onClick={()=>{
          if(confirm('¿Eliminar '+f.codigo+' de '+f.estudianteNombre+'?')) void ejecutar(async()=>{
            await api('inscripciones/'+f.id,'DELETE');await cargar();avisar('Inscripción eliminada')
          })
        }}>Eliminar</button>}</td>
      </tr>)}</tbody></table>{!visibles.length && <p>{ocupado?'Cargando…':'Sin resultados'}</p>}</div>
    </main>
    {datos && <dialog ref={d=>{if(d && !d.open)d.showModal()}} onCancel={()=>setDatos(null)}>
      <form onSubmit={e=>{
        e.preventDefault()
        void ejecutar(async()=>{
          await api('inscripciones'+(id?'/'+id:''),id?'PUT':'POST',{...datos,cursoId:Number(datos.cursoId),valor:Number(datos.valor)})
          setDatos(null);buscar('');filtrar('');await cargar();avisar('Inscripción guardada')
        })
      }}>
        <h2>{id?'Editar':'Nueva'} inscripción</h2>
        {campos.map(k=>{
          function cambiar(v:string) {
            setDatos({...datos!,[k]:v});setError('')
            setRemotos(prev=>{const copia={...prev};delete copia[k];return copia})
          }
          return <label key={k}>{etiquetas[k]}
            {k==='cursoId' || k==='estado' ? <select value={datos[k]} onChange={e=>cambiar(e.target.value)}>
              {k==='estado'?<><option>ACTIVA</option><option>RETIRADA</option></>:
                <><option value="">Elige un curso</option>{cursos.map(c=><option key={c.id} value={c.id}>{c.nombre} · {c.cupo-c.ocupados} libres</option>)}</>}
            </select>:<input type={k==='fechaInscripcion'?'date':'text'} value={datos[k]} onChange={e=>cambiar(e.target.value)}/>}
            {errores[k] && <em>{errores[k]}</em>}
          </label>
        })}
        {error && <p role="alert">{error}</p>}
        <footer><button type="button" className="simple" onClick={()=>{setDatos(null);setError('')}}>Cancelar</button>
        <button disabled={ocupado || !!Object.keys(errores).length}>Guardar</button></footer>
      </form>
    </dialog>}
  </>
}
