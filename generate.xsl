<?xml version="1.0" encoding="UTF-8"?>
<!--
  ============================================================================
  generate.xsl  -  Usine logicielle "Ecole" : XMI (UML 2 / Visual Paradigm) vers Java
  ............................................................................
  Un seul transformateur pour les 3 lignes de produit :
      ecole_publique.xmi  |  ecole_privee.xmi  |  ecole_formation.xmi

  Pour chaque classe UML du modele, genere :
    - la classe Java (attributs, constructeurs, getters/setters)
    - les associations (List<> ou reference simple, synchronisation bidirectionnelle)
    - les operations (squelettes avec TODO)
    - les contraintes OCL (commentaires UML) traduites en methodes verifierXxx()
      + validate() / valider()
  Et une classe fabrique <Categorie>Factory (une par ligne de produit).

  Necessite un processeur XSLT 2.0+ (Saxon HE/PE/EE).

  Utilisation (exemple) :
    java -jar saxon-he.jar -s:ecole_publique.xmi  -xsl:generate.xsl outputDir=src/
    java -jar saxon-he.jar -s:ecole_privee.xmi    -xsl:generate.xsl outputDir=src/
    java -jar saxon-he.jar -s:ecole_formation.xmi -xsl:generate.xsl outputDir=src/

  Parametres (optionnels) :
    outputDir : repertoire racine de sortie            (defaut : src/)
    package   : package Java                            (defaut : ecole.<categorie>)
    categorie : nom de la ligne de produit              (defaut : deduit du nom du fichier)
  ============================================================================
-->
<xsl:stylesheet version="2.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:xs="http://www.w3.org/2001/XMLSchema"
    xmlns:xmi="http://schema.omg.org/spec/XMI/2.1"
    xmlns:uml="http://schema.omg.org/spec/UML/2.0"
    xmlns:f="urn:usine-ecole:functions"
    exclude-result-prefixes="xs xmi uml f">

  <xsl:output method="text" encoding="UTF-8"/>
  <xsl:strip-space elements="*"/>

  <!-- ===================== Parametres ===================== -->
  <xsl:param name="outputDir" select="'src/'"/>

  <xsl:variable name="fileName"
      select="replace(tokenize(string(base-uri(/)), '/')[last()], '\.xmi$', '')"/>

  <!-- ex. ecole_publique -> publique -->
  <xsl:param name="categorie"
      select="if (contains($fileName, '_')) then substring-after($fileName, '_')
              else if ($fileName != '') then $fileName else 'ecole'"/>

  <xsl:param name="package" select="concat('ecole.', lower-case($categorie))"/>

  <!-- ex. ecole_publique -> EcolePublique -->
  <xsl:variable name="factoryBase"
      select="string-join(for $t in tokenize(if ($fileName != '') then $fileName else 'ecole', '_')
                          return f:cap($t), '')"/>

  <xsl:variable name="dir"
      select="concat($outputDir, if (ends-with($outputDir, '/')) then '' else '/',
                     replace($package, '\.', '/'), '/')"/>

  <xsl:variable name="nl" select="'&#10;'"/>

  <!-- ===================== Index par xmi:id ===================== -->
  <xsl:key name="byId" match="*[@xmi:id]" use="@xmi:id"/>

  <!-- ===================== Fonctions utilitaires ===================== -->
  <xsl:function name="f:cap" as="xs:string">
    <xsl:param name="s" as="xs:string"/>
    <xsl:sequence select="concat(upper-case(substring($s, 1, 1)), substring($s, 2))"/>
  </xsl:function>

  <xsl:function name="f:uncap" as="xs:string">
    <xsl:param name="s" as="xs:string"/>
    <xsl:sequence select="concat(lower-case(substring($s, 1, 1)), substring($s, 2))"/>
  </xsl:function>

  <!-- Type UML (DataType) -> type Java -->
  <xsl:function name="f:jtype" as="xs:string">
    <xsl:param name="t" as="attribute()?"/>
    <xsl:variable name="n" select="if (exists($t)) then string((key('byId', string($t), root($t))[1])/@name) else ''"/>
    <xsl:sequence select="
      if ($n = '') then 'Object'
      else if ($n = ('int','Integer','integer')) then 'int'
      else if ($n = ('float','Float','real')) then 'float'
      else if ($n = ('double','Double')) then 'double'
      else if ($n = ('long','Long')) then 'long'
      else if ($n = ('boolean','Boolean','bool')) then 'boolean'
      else if ($n = ('string','String')) then 'String'
      else if ($n = ('date','Date')) then 'Date'
      else $n"/>
  </xsl:function>

  <!-- Une extremite d'association est-elle multivaluee ? -->
  <xsl:function name="f:many" as="xs:boolean">
    <xsl:param name="end" as="element()"/>
    <xsl:variable name="u" select="string($end/upperValue/@value)"/>
    <xsl:sequence select="$u = ('*', '-1') or (number($u) &gt; 1)"/>
  </xsl:function>

  <!-- Nom de champ associe a une extremite -->
  <xsl:function name="f:fieldName" as="xs:string">
    <xsl:param name="className" as="xs:string"/>
    <xsl:param name="many" as="xs:boolean"/>
    <xsl:sequence select="concat(f:uncap($className), if ($many) then 's' else '')"/>
  </xsl:function>

  <!-- La classe et toutes ses classes meres -->
  <xsl:function name="f:lineage" as="element()*">
    <xsl:param name="c" as="element()"/>
    <xsl:sequence select="$c, for $g in $c/generalization return f:lineage(key('byId', string($g/@general), root($c)))"/>
  </xsl:function>

  <!-- ========== Traduction OCL -> Java (sous-ensemble usuel) ========== -->
  <xsl:function name="f:ocl2java" as="xs:string">
    <xsl:param name="ocl" as="xs:string"/>
    <xsl:variable name="s0" select="normalize-space($ocl)"/>
    <!-- 'abc' -> "abc" -->
    <xsl:variable name="s1" select="replace($s0, &quot;'([^']*)'&quot;, '&quot;$1&quot;')"/>
    <!-- Set{...}->includes(self.x) -->
    <xsl:variable name="s2"
        select="replace($s1, '^Set\{(.*)\}\s*-&gt;\s*includes\(\s*(self\.\w+)\s*\)$',
                        'java.util.Arrays.asList($1).contains($2)')"/>
    <!-- self.x <> '' -->
    <xsl:variable name="s3"
        select="replace($s2, '(self(\.\w+)+)\s*&lt;&gt;\s*&quot;&quot;', '($1 != null &amp;&amp; !$1.isEmpty())')"/>
    <!-- a <> b -->
    <xsl:variable name="s4"
        select="replace($s3, '(self\.\w+|&quot;[^&quot;]*&quot;)\s*&lt;&gt;\s*(self\.\w+|&quot;[^&quot;]*&quot;)',
                        '!java.util.Objects.equals($1, $2)')"/>
    <!-- not x.oclIsUndefined() / x.oclIsUndefined() -->
    <xsl:variable name="s5" select="replace($s4, 'not\s+(self\.\w+)\.oclIsUndefined\(\)', '$1 != null')"/>
    <xsl:variable name="s6" select="replace($s5, '(self\.\w+)\.oclIsUndefined\(\)', '$1 == null')"/>
    <!-- operateurs logiques -->
    <xsl:variable name="s7" select="replace($s6, '\s+and\s+', ' &amp;&amp; ')"/>
    <xsl:variable name="s8" select="replace($s7, '\s+or\s+', ' || ')"/>
    <xsl:variable name="s9" select="replace($s8, '(^|[\s(])not\s+', '$1!')"/>
    <xsl:variable name="s10" select="replace($s9, '(\s)=(\s)', '$1==$2')"/>
    <xsl:variable name="s11" as="xs:string*">
      <xsl:analyze-string select="replace($s10, '\.size\(\)', '.length()')" regex="self(\.\w+(\(\))?)+">
        <xsl:matching-substring>
          <xsl:sequence select="string-join(('this', for $p in tokenize(substring-after(., 'self.'), '\.')
              return if (ends-with($p, '()')) then $p else concat('get', f:cap($p), '()')), '.')"/>
        </xsl:matching-substring>
        <xsl:non-matching-substring><xsl:sequence select="."/></xsl:non-matching-substring>
      </xsl:analyze-string>
    </xsl:variable>
    <xsl:sequence select="string-join($s11, '')"/>
  </xsl:function>

  <!-- Attributs references par self.xxx dans une expression OCL -->
  <xsl:function name="f:ocl-attrs" as="xs:string*">
    <xsl:param name="ocl" as="xs:string"/>
    <xsl:sequence select="distinct-values(analyze-string($ocl, 'self\.(\w+)')//*:group/string(.))"/>
  </xsl:function>

  <!-- ===================== Point d'entree ===================== -->
  <xsl:template match="/">
    <xsl:variable name="classes" select="xmi:XMI/*:Model/*[self::ownedMember or self::packagedElement][@xmi:type='uml:Class']"/>

    <xsl:message>[usine-ecole] ligne de produit : <xsl:value-of select="$categorie"/>
      | package : <xsl:value-of select="$package"/>
      | classes : <xsl:value-of select="string-join($classes/@name, ', ')"/></xsl:message>

    <xsl:for-each select="$classes">
      <xsl:result-document href="{concat($dir, @name, '.java')}" method="text" encoding="UTF-8">
        <xsl:apply-templates select="." mode="java-class"/>
      </xsl:result-document>
    </xsl:for-each>

    <xsl:result-document href="{concat($dir, $factoryBase, 'Factory.java')}" method="text" encoding="UTF-8">
      <xsl:call-template name="factory">
        <xsl:with-param name="classes" select="$classes"/>
      </xsl:call-template>
    </xsl:result-document>
  </xsl:template>

  <!-- ===================== Classe Java ===================== -->
  <xsl:template match="ownedMember[@xmi:type='uml:Class'] | packagedElement[@xmi:type='uml:Class']" mode="java-class">
    <xsl:variable name="c" select="."/>
    <xsl:variable name="cid" select="string(@xmi:id)"/>
    <xsl:variable name="attrs" select="ownedAttribute[@xmi:type='uml:Property']"/>
    <xsl:variable name="parent" select="if (generalization) then key('byId', string(generalization[1]/@general)) else ()"/>
    <xsl:variable name="known" as="xs:string*">
      <xsl:for-each select="f:lineage($c)">
        <xsl:variable name="id" select="string(@xmi:id)"/>
        <xsl:sequence select="for $a in ownedAttribute return string($a/@name)"/>
        <xsl:for-each select="/xmi:XMI/*:Model/*[@xmi:type='uml:Association'][ownedEnd/@type = $id]">
          <xsl:variable name="o" select="(ownedEnd[@type != $id], ownedEnd[2])[1]"/>
          <xsl:sequence select="f:fieldName(string(key('byId', $o/@type)/@name), f:many($o))"/>
        </xsl:for-each>
      </xsl:for-each>
    </xsl:variable>

    <!-- Associations dont cette classe est une extremite -->
    <xsl:variable name="assocs"
        select="/xmi:XMI/*:Model/*[self::ownedMember or self::packagedElement][@xmi:type='uml:Association'][ownedEnd/@type = $cid]"/>

    <!-- Contraintes OCL (commentaires relies a la classe ou a l'un de ses attributs) -->
    <xsl:variable name="ownIds" select="($cid, $attrs/@xmi:id)"/>
    <xsl:variable name="links"
        select="/xmi:XMI/*:Model/*[self::ownedMember or self::packagedElement][@xmi:type='uml:Constraint'][@from = $ownIds or @to = $ownIds]"/>
    <xsl:variable name="comments"
        select="for $k in $links return
                (key('byId', ($k/@from, $k/@to))[@xmi:type='uml:Comment'])[1]"/>

    <xsl:text>package </xsl:text><xsl:value-of select="$package"/><xsl:text>;</xsl:text>
    <xsl:value-of select="$nl"/><xsl:value-of select="$nl"/>
    <xsl:text>import java.util.*;</xsl:text>
    <xsl:value-of select="$nl"/><xsl:value-of select="$nl"/>
    <xsl:text>/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : </xsl:text>
    <xsl:value-of select="$categorie"/><xsl:text>).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public </xsl:text><xsl:if test="@isAbstract = 'true'"><xsl:text>abstract </xsl:text></xsl:if>
    <xsl:text>class </xsl:text><xsl:value-of select="@name"/>
    <xsl:if test="$parent"><xsl:text> extends </xsl:text><xsl:value-of select="$parent/@name"/></xsl:if>
    <xsl:text> {

</xsl:text>

    <!-- ========== Attributs ========== -->
    <xsl:for-each select="$attrs">
      <xsl:text>    </xsl:text>
      <xsl:value-of select="if (@visibility = ('public','protected','private')) then @visibility else 'private'"/>
      <xsl:text> </xsl:text>
      <xsl:value-of select="f:jtype(@type)"/><xsl:text> </xsl:text>
      <xsl:value-of select="@name"/><xsl:text>;</xsl:text>
      <xsl:value-of select="$nl"/>
    </xsl:for-each>

    <!-- ========== Champs d'association ========== -->
    <xsl:for-each select="$assocs">
      <xsl:variable name="me" select="ownedEnd[@type = $cid][1]"/>
      <xsl:variable name="other" select="(ownedEnd[@type != $cid], ownedEnd[2])[1]"/>
      <xsl:variable name="oname" select="string(key('byId', $other/@type)/@name)"/>
      <xsl:variable name="om" select="f:many($other)"/>
      <xsl:text>    private </xsl:text>
      <xsl:choose>
        <xsl:when test="$om">
          <xsl:text>List&lt;</xsl:text><xsl:value-of select="$oname"/><xsl:text>&gt; </xsl:text>
          <xsl:value-of select="f:fieldName($oname, true())"/>
          <xsl:text> = new ArrayList&lt;&gt;();</xsl:text>
        </xsl:when>
        <xsl:otherwise>
          <xsl:value-of select="$oname"/><xsl:text> </xsl:text>
          <xsl:value-of select="f:fieldName($oname, false())"/><xsl:text>;</xsl:text>
        </xsl:otherwise>
      </xsl:choose>
      <xsl:value-of select="$nl"/>
    </xsl:for-each>

    <!-- ========== Constructeurs ========== -->
    <xsl:text>
    public </xsl:text><xsl:value-of select="@name"/><xsl:text>() {
    }
</xsl:text>
    <xsl:if test="exists($attrs)">
      <xsl:text>
    public </xsl:text><xsl:value-of select="@name"/><xsl:text>(</xsl:text>
      <xsl:value-of select="string-join(for $a in $attrs return concat(f:jtype($a/@type), ' ', $a/@name), ', ')"/>
      <xsl:text>) {
</xsl:text>
      <xsl:for-each select="$attrs">
        <xsl:text>        this.</xsl:text><xsl:value-of select="@name"/>
        <xsl:text> = </xsl:text><xsl:value-of select="@name"/><xsl:text>;</xsl:text>
        <xsl:value-of select="$nl"/>
      </xsl:for-each>
      <xsl:text>    }
</xsl:text>
    </xsl:if>

    <!-- ========== Getters / setters ========== -->
    <xsl:for-each select="$attrs">
      <xsl:variable name="jt" select="f:jtype(@type)"/>
      <xsl:text>
    public </xsl:text><xsl:value-of select="$jt"/><xsl:text> get</xsl:text>
      <xsl:value-of select="f:cap(@name)"/><xsl:text>() {
        return </xsl:text><xsl:value-of select="@name"/><xsl:text>;
    }

    public void set</xsl:text><xsl:value-of select="f:cap(@name)"/>
      <xsl:text>(</xsl:text><xsl:value-of select="$jt"/><xsl:text> </xsl:text>
      <xsl:value-of select="@name"/><xsl:text>) {
        this.</xsl:text><xsl:value-of select="@name"/><xsl:text> = </xsl:text>
      <xsl:value-of select="@name"/><xsl:text>;
    }
</xsl:text>
    </xsl:for-each>

    <!-- ========== Methodes d'association ========== -->
    <xsl:for-each select="$assocs">
      <xsl:variable name="me" select="ownedEnd[@type = $cid][1]"/>
      <xsl:variable name="other" select="(ownedEnd[@type != $cid], ownedEnd[2])[1]"/>
      <xsl:variable name="oname" select="string(key('byId', $other/@type)/@name)"/>
      <xsl:variable name="om" select="f:many($other)"/>
      <xsl:variable name="mm" select="f:many($me)"/>
      <xsl:variable name="fld" select="f:fieldName($oname, $om)"/>
      <xsl:variable name="cname" select="string($c/@name)"/>

      <!-- code de liaison / deliaison cote oppose -->
      <xsl:variable name="link"
          select="if ($mm) then concat('x.add', $cname, '(this);') else concat('x.set', $cname, '(this);')"/>
      <xsl:variable name="unlink"
          select="if ($mm) then concat('x.remove', $cname, '(this);') else concat('x.set', $cname, '(null);')"/>

      <xsl:choose>
        <xsl:when test="$om">
          <xsl:text>
    public List&lt;</xsl:text><xsl:value-of select="$oname"/><xsl:text>&gt; get</xsl:text>
          <xsl:value-of select="f:cap($fld)"/><xsl:text>() {
        return Collections.unmodifiableList(</xsl:text><xsl:value-of select="$fld"/><xsl:text>);
    }

    public void add</xsl:text><xsl:value-of select="$oname"/><xsl:text>(</xsl:text>
          <xsl:value-of select="$oname"/><xsl:text> x) {
        if (x != null &amp;&amp; !</xsl:text><xsl:value-of select="$fld"/><xsl:text>.contains(x)) {
            </xsl:text><xsl:value-of select="$fld"/><xsl:text>.add(x);
            </xsl:text><xsl:value-of select="$link"/><xsl:text>
        }
    }

    public void remove</xsl:text><xsl:value-of select="$oname"/><xsl:text>(</xsl:text>
          <xsl:value-of select="$oname"/><xsl:text> x) {
        if (x != null &amp;&amp; </xsl:text><xsl:value-of select="$fld"/><xsl:text>.remove(x)) {
            </xsl:text><xsl:value-of select="$unlink"/><xsl:text>
        }
    }
</xsl:text>
        </xsl:when>
        <xsl:otherwise>
          <xsl:text>
    public </xsl:text><xsl:value-of select="$oname"/><xsl:text> get</xsl:text>
          <xsl:value-of select="f:cap($fld)"/><xsl:text>() {
        return </xsl:text><xsl:value-of select="$fld"/><xsl:text>;
    }

    public void set</xsl:text><xsl:value-of select="$oname"/><xsl:text>(</xsl:text>
          <xsl:value-of select="$oname"/><xsl:text> x) {
        </xsl:text><xsl:value-of select="$oname"/><xsl:text> old = this.</xsl:text>
          <xsl:value-of select="$fld"/><xsl:text>;
        if (old == x) {
            return;
        }
        this.</xsl:text><xsl:value-of select="$fld"/><xsl:text> = x;
        if (old != null) {
            </xsl:text><xsl:value-of select="replace($unlink, '^x\.', 'old.')"/><xsl:text>
        }
        if (x != null) {
            </xsl:text><xsl:value-of select="$link"/><xsl:text>
        }
    }
</xsl:text>
        </xsl:otherwise>
      </xsl:choose>
    </xsl:for-each>

    <!-- ========== Operations UML ========== -->
    <xsl:for-each select="ownedOperation[@xmi:type='uml:Operation']">
      <xsl:variable name="ret" select="ownedParameter[@kind='return']"/>
      <xsl:variable name="rtype" select="if ($ret/@type) then f:jtype($ret/@type) else 'void'"/>
      <xsl:variable name="params"
          select="ownedParameter[@xmi:type='uml:Parameter'][not(@kind='return')][@name]"/>
      <xsl:text>
    </xsl:text>
      <xsl:value-of select="if (@visibility = ('public','protected','private')) then @visibility else 'public'"/>
      <xsl:text> </xsl:text>
      <xsl:if test="@isStatic = 'true'"><xsl:text>static </xsl:text></xsl:if>
      <xsl:value-of select="$rtype"/><xsl:text> </xsl:text><xsl:value-of select="@name"/>
      <xsl:text>(</xsl:text>
      <xsl:value-of select="string-join(for $p in $params return concat(f:jtype($p/@type), ' ', $p/@name), ', ')"/>
      <xsl:text>) {
        throw new UnsupportedOperationException("Operation UML non implementee : </xsl:text>
      <xsl:value-of select="$c/@name"/><xsl:text>.</xsl:text><xsl:value-of select="@name"/>
      <xsl:text>");
</xsl:text>
      <xsl:text>    }
</xsl:text>
    </xsl:for-each>

    <!-- ========== Contraintes OCL ========== -->
    <xsl:variable name="constraints" as="element(constraint)*">
      <xsl:for-each select="ownedRule">
        <constraint name="{@name}" ocl="{normalize-space(specification/body)}"/>
      </xsl:for-each>
      <xsl:for-each select="$comments">
        <xsl:for-each select="tokenize(string(@body), '\n\s*\n')">
          <xsl:variable name="blk" select="normalize-space(.)"/>
          <xsl:if test="matches($blk, '^\{\s*\w+\s*:.*\}$')">
            <constraint name="{replace($blk, '^\{\s*(\w+)\s*:.*$', '$1')}"
                        ocl="{replace($blk, '^\{\s*\w+\s*:\s*(.*)\}$', '$1')}"/>
          </xsl:if>
        </xsl:for-each>
      </xsl:for-each>
    </xsl:variable>

    <xsl:for-each select="$constraints">
      <xsl:variable name="ocl" select="string(@ocl)"/>
      <xsl:variable name="unknown"
          select="f:ocl-attrs($ocl)[not(. = $known)]"/>
      <xsl:if test="exists($unknown)">
        <xsl:message>[usine-ecole] contrainte OCL <xsl:value-of select="@name"/> non traduite pour <xsl:value-of select="$c/@name"/> : attribut(s) absent(s) <xsl:value-of select="string-join($unknown, ', ')"/></xsl:message>
      </xsl:if>
      <xsl:text>
    /** Contrainte OCL </xsl:text><xsl:value-of select="@name"/><xsl:text> : </xsl:text>
      <xsl:value-of select="replace($ocl, '\*/', '* /')"/><xsl:text> */
    public boolean verifier</xsl:text><xsl:value-of select="@name"/><xsl:text>() {
</xsl:text>
      <xsl:choose>
        <xsl:when test="exists($unknown)">
          <xsl:text>        throw new UnsupportedOperationException("Contrainte OCL </xsl:text>
          <xsl:value-of select="@name"/><xsl:text> non supportee : attribut(s) </xsl:text>
          <xsl:value-of select="string-join($unknown, ', ')"/>
          <xsl:text> absent(s) de </xsl:text><xsl:value-of select="$c/@name"/>
          <xsl:text>");
</xsl:text>
        </xsl:when>
        <xsl:otherwise>
          <xsl:variable name="nav" select="matches($ocl, 'self\.\w+\.(paiement|etudiant|email|montant)')"/>
          <xsl:if test="$nav"><xsl:text>        try {
    </xsl:text></xsl:if>
          <xsl:text>        return </xsl:text><xsl:value-of select="f:ocl2java($ocl)"/><xsl:text>;
</xsl:text>
          <xsl:if test="$nav"><xsl:text>        } catch (NullPointerException e) {
            return false;
        }
</xsl:text></xsl:if>
        </xsl:otherwise>
      </xsl:choose>
      <xsl:text>    }
</xsl:text>
    </xsl:for-each>

    <!-- validate() / valider() -->
    <xsl:text>
    /** Retourne la liste des contraintes violees (vide si l'objet est valide). */
    public List&lt;String&gt; validate() {
        List&lt;String&gt; errors = new ArrayList&lt;&gt;();
</xsl:text>
    <xsl:if test="$parent"><xsl:text>        errors.addAll(super.validate());
</xsl:text></xsl:if>
    <xsl:for-each select="$constraints">
      <xsl:if test="empty(f:ocl-attrs(string(@ocl))[not(. = $known)])">
        <xsl:text>        if (!verifier</xsl:text><xsl:value-of select="@name"/>
        <xsl:text>()) {
            errors.add("</xsl:text><xsl:value-of select="@name"/><xsl:text>");
        }
</xsl:text>
      </xsl:if>
    </xsl:for-each>
    <xsl:text>        return errors;
    }

    /** Leve une IllegalStateException si au moins une contrainte est violee. */
    public void valider() {
        List&lt;String&gt; errors = validate();
        if (!errors.isEmpty()) {
            throw new IllegalStateException("</xsl:text><xsl:value-of select="@name"/>
    <xsl:text> invalide : " + errors);
        }
    }

    @Override
    public String toString() {
        return "</xsl:text><xsl:value-of select="@name"/><xsl:text>{</xsl:text>
    <xsl:value-of select="string-join(
        for $i in 1 to count($attrs) return concat(if ($i gt 1) then ', ' else '', $attrs[$i]/@name, '=&quot; + ', $attrs[$i]/@name, ' + &quot;'),
        '')"/>
    <xsl:text>}";
    }
}
</xsl:text>
  </xsl:template>

  <!-- ===================== Fabrique de la ligne de produit ===================== -->
  <xsl:template name="factory">
    <xsl:param name="classes" as="element()*"/>
    <xsl:text>package </xsl:text><xsl:value-of select="$package"/><xsl:text>;
</xsl:text>
    <xsl:if test="exists($classes/ownedAttribute[@xmi:type='uml:Property'][f:jtype(@type) = 'Date'])">
      <xsl:text>
import java.util.Date;
</xsl:text>
    </xsl:if>
    <xsl:text>
/**
 * Fabrique de la ligne de produit "</xsl:text><xsl:value-of select="$categorie"/><xsl:text>".
 * Generee automatiquement a partir du modele UML.
 */
public final class </xsl:text><xsl:value-of select="$factoryBase"/><xsl:text>Factory {

    private </xsl:text><xsl:value-of select="$factoryBase"/><xsl:text>Factory() {
    }
</xsl:text>
    <xsl:for-each select="$classes[not(@isAbstract = 'true')]">
      <xsl:variable name="attrs" select="ownedAttribute[@xmi:type='uml:Property']"/>
      <xsl:text>
    public static </xsl:text><xsl:value-of select="@name"/><xsl:text> creer</xsl:text>
      <xsl:value-of select="@name"/><xsl:text>() {
        return new </xsl:text><xsl:value-of select="@name"/><xsl:text>();
    }
</xsl:text>
      <xsl:if test="exists($attrs)">
        <xsl:text>
    public static </xsl:text><xsl:value-of select="@name"/><xsl:text> creer</xsl:text>
        <xsl:value-of select="@name"/><xsl:text>(</xsl:text>
        <xsl:value-of select="string-join(for $a in $attrs return concat(f:jtype($a/@type), ' ', $a/@name), ', ')"/>
        <xsl:text>) {
        return new </xsl:text><xsl:value-of select="@name"/><xsl:text>(</xsl:text>
        <xsl:value-of select="string-join($attrs/@name, ', ')"/><xsl:text>);
    }
</xsl:text>
      </xsl:if>
    </xsl:for-each>
    <xsl:text>}
</xsl:text>
  </xsl:template>

</xsl:stylesheet>
