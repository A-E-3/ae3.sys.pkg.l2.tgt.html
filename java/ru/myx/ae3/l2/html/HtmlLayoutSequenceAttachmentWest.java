package ru.myx.ae3.l2.html;

import org.w3c.dom.Element;

import ru.myx.ae3.base.Base;
import ru.myx.ae3.base.BaseArray;
import ru.myx.ae3.base.BaseList;
import ru.myx.ae3.base.BaseObject;
import ru.myx.ae3.base.BaseProperty;
import ru.myx.ae3.ecma.Ecma;

class HtmlLayoutSequenceAttachmentWest<T extends HtmlDomTargetContext<T>> extends HtmlLayoutDefinition<T> {
	
	public static final HtmlLayoutSequenceAttachmentWest<?>	INSTANCE	= new HtmlLayoutSequenceAttachmentWest<>();
	
	
	private HtmlLayoutSequenceAttachmentWest() {
	
		//
	}
	
	
	@Override
	public BaseObject onExecute(
			final T context,
			final BaseObject layout) {
	
		context.dump( "SEQUENCE-ATTACHMENT-WEST: execute, layout=" + layout.baseGet( "layout", BaseObject.UNDEFINED ) );
		final BaseArray array = layout.baseGet( "elements", BaseObject.UNDEFINED ).baseArray();
		if (array == null) {
			return null;
		}
		context.dump( "setSequenceAttachmentWest: " + array.length() );
		final Element block = context.html.createElement( "table" );
		block.setAttribute( "width", "100%" );
		// block.setAttribute( "style", "padding-left:10px" );
		{
			final Element col = context.html.createElement( "col" );
			col.setAttribute( "width", "0%" );
			block.appendChild( col );
		}
		{
			final Element col = context.html.createElement( "col" );
			col.setAttribute( "width", "100%" );
			block.appendChild( col );
		}
		context.setElement( block );
		context.targetElement = block;
		return context.enterSequence( this, array );
	}
	
	
	@Override
	public BaseObject onNest(
			final T target,
			final BaseObject layout) {
	
		target.dump( "SEQUENCE-ATTACHMENT-WEST: onBeforeNest, layout=" + layout.baseGet( "layout", BaseObject.UNDEFINED ) );
		if (!"replacement".equals( Base.getString( layout, "layout", "" ).trim() )) {
			return target.onNest( target, layout );
		}
		final BaseObject cell1 = BaseObject.createObject();
		cell1.baseDefine( "layout", "html-td", BaseProperty.ATTRS_MASK_WEN );
		cell1.baseDefine( "valign", "top", BaseProperty.ATTRS_MASK_WEN );
		cell1.baseDefine( "content", layout.baseGet( "attachment", BaseObject.UNDEFINED ), BaseProperty.ATTRS_MASK_WEN );
		final BaseObject cell2 = BaseObject.createObject(layout);
		cell2.baseDefine( "layout", "html-td", BaseProperty.ATTRS_MASK_WEN );
		cell2.baseDefine( "valign", "top", BaseProperty.ATTRS_MASK_WEN );
		final BaseList<Object> cells = BaseObject.createArray(2);
		cells.baseDefaultPush( cell1 );
		cells.baseDefaultPush( cell2 );
		final BaseObject row = BaseObject.createObject();
		row.baseDefine( "layout", "html-tr", BaseProperty.ATTRS_MASK_WEN );
		row.baseDefine( "elements", cells, BaseProperty.ATTRS_MASK_WEN );
		target.dump( "SEQUENCE-ATTACHMENT-WEST: onBeforeNest, replacement=" + Ecma.toEcmaSourceCompact( row ) );
		return target.onNest( target, row );
	}
}
